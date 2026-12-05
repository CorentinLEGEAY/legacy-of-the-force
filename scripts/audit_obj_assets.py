"""Validate the actual referenced OBJ/MTL/atlas resources in a production JAR.

Static checks cannot certify appearance, native model baking or frame time.
"""
import math
from pathlib import PurePosixPath


def resource(identifier):
    namespace,path=identifier.split(':',1)
    assert '..' not in PurePosixPath(path).parts and not path.startswith('/'),identifier
    return f'assets/{namespace}/{path}'


def inspect_mesh(package,path):
    vertices=[];uvs=[];normals=[];faces=[];libraries=[];used=set()
    material=None
    for line in package.read(path).decode('utf-8').splitlines():
        fields=line.split()
        if not fields or fields[0].startswith('#'):continue
        tag,*values=fields
        if tag in ('v','vt','vn'):
            data=tuple(map(float,values))
            assert all(math.isfinite(v) for v in data),(path,'nonfinite',line)
            if tag=='v':
                assert len(data)==3,(path,line)
                vertices.append(data)
            elif tag=='vt':
                assert len(data)==2 and all(-1e-6<=v<=1.000001 for v in data),(path,'UV outside stitched sprite',line)
                uvs.append(data)
            else:
                assert len(data)==3 and abs(sum(v*v for v in data)-1)<1e-4,(path,'non-unit normal',line)
                normals.append(data)
        elif tag=='mtllib':libraries.extend(values)
        elif tag=='usemtl':material=values[0];used.add(material)
        elif tag=='f':
            assert material and len(values) in (3,4),(path,'unsupported/untagged face',line)
            refs=[tuple(map(int,v.split('/'))) for v in values]
            assert all(len(ref)==3 for ref in refs),(path,'missing UV/normal',line)
            for ref in refs:
                assert all(1<=n<=limit for n,limit in zip(ref,(len(vertices),len(uvs),len(normals)))),(path,'invalid index',line)
            a,b,c=(vertices[ref[0]-1] for ref in refs[:3])
            ab=[b[k]-a[k] for k in range(3)];ac=[c[k]-a[k] for k in range(3)]
            cross=(ab[1]*ac[2]-ab[2]*ac[1],ab[2]*ac[0]-ab[0]*ac[2],ab[0]*ac[1]-ab[1]*ac[0])
            assert sum(v*v for v in cross)>1e-18,(path,'degenerate face',line)
            assert all(sum(cross[k]*normals[ref[2]-1][k] for k in range(3))>0 for ref in refs),(path,'normal/winding disagreement',line)
            faces.append(refs)
    assert vertices and faces and libraries,(path,'empty mesh/material library')
    materials={}
    for library in libraries:
        assert '/' not in library and '\\' not in library and library not in ('.','..'),(path,library)
        material_path=str(PurePosixPath(path).parent/library)
        current=None
        for line in package.read(material_path).decode('utf-8').splitlines():
            values=line.split()
            if not values or values[0].startswith('#'):continue
            if values[0]=='newmtl':current=values[1];materials[current]={}
            elif current and values[0] in ('map_Kd','neoforge_TintIndex'):
                materials[current][values[0]]=values[-1]
    for name in used:
        assert name in materials and 'map_Kd' in materials[name],(path,'unresolved material',name)
        assert int(materials[name].get('neoforge_TintIndex',-1)) in (-1,0,1,2),(path,'unsupported paint channel',name)
    return len(faces),{materials[name]['map_Kd'] for name in used}


def audit_obj_models(package,parsed):
    cache={};model_count=0;slots_checked=0
    for path,model in parsed.items():
        if not path.startswith('assets/legacyoftheforce/models/') or model.get('loader')!='neoforge:obj':continue
        model_count+=1;mesh=resource(model['model'])
        if mesh not in cache:cache[mesh]=inspect_mesh(package,mesh)
        for slot in cache[mesh][1]|{'#particle'}:
            seen=set()
            while slot.startswith('#'):
                assert slot not in seen,(path,'cyclic texture alias',slot)
                seen.add(slot);slot=model['textures'][slot[1:]]
            texture=resource(slot.replace(':',':textures/',1))+'.png'
            assert package.read(texture).startswith(b'\x89PNG\r\n\x1a\n'),(path,'invalid texture',texture)
            slots_checked+=1
    assert model_count and cache,'No referenced OBJ models'
    return {'referencedObjModels':model_count,'uniqueReferencedObjMeshes':len(cache),
            'uniqueMeshFaces':sum(value[0] for value in cache.values()),'resolvedTextureSlots':slots_checked}


def audit_material_programs(package,parsed):
    model_types={model.get('render_type') for path,model in parsed.items()
                 if path.startswith('assets/legacyoftheforce/models/')}
    custom={name for name in model_types if isinstance(name,str) and name.startswith('legacyoftheforce:')}
    expected={'legacyoftheforce:precision_metal','legacyoftheforce:precision_crystal'}
    assert custom<=expected,('Unregistered material pass',custom-expected)
    if not custom:return {'nativeMaterialPrograms':0,'roughnessSurfaceTextures':0}
    assert 'com/legacyoftheforce/client/PrecisionMaterialRenderTypes.class' in package.namelist()
    for kind in ('metal','crystal'):
        path=f'assets/legacyoftheforce/shaders/core/precision_{kind}.json'
        program=parsed[path]
        assert program['vertex']=='legacyoftheforce:precision_item' and program['fragment']==f'legacyoftheforce:precision_{kind}'
        assert {entry['name'] for entry in program['samplers']}=={'Sampler0','Sampler1','Sampler2'}
        uniforms={entry['name']:entry for entry in program['uniforms']}
        assert uniforms['MaterialHighlights']['type']=='float' and uniforms['MaterialHighlights']['count']==1
        for key,suffix in (('vertex','vsh'),('fragment','fsh')):
            shader=resource(program[key].replace(':',':shaders/core/',1))+'.'+suffix
            code=package.read(shader).decode('utf-8');assert code.startswith('#version 150') and 'void main()' in code,shader
    surfaces=[name for name in package.namelist() if name.startswith('assets/legacyoftheforce/textures/item/precision/') and name.endswith('_surface.png')]
    assert surfaces,'No material surface maps packaged'
    for name in surfaces:
        raw=package.read(name)
        assert raw[:8]==b'\x89PNG\r\n\x1a\n' and raw[24]==8 and raw[25]==6,(name,'Expected8-bitRGBA roughness marker')
        assert int.from_bytes(raw[16:20],'big')==int.from_bytes(raw[20:24],'big')==128
    return {'nativeMaterialPrograms':2,'roughnessSurfaceTextures':len(surfaces)}
