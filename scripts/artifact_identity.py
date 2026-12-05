"""Resolve the single versioned mod artifact from the same properties used by Gradle."""
from pathlib import Path
import re


def artifact_identity(repo):
    values = {}
    for line in (Path(repo)/'gradle.properties').read_text(encoding='utf-8-sig').splitlines():
        match = re.fullmatch(r'\s*(mod_id|mod_version)\s*=\s*(.*?)\s*', line)
        if match is None:
            continue
        key, value = match.groups()
        if key in values:
            raise ValueError(f'Duplicate artifact property: {key}')
        values[key] = value
    if not re.fullmatch(r'[a-z][a-z0-9_]{1,63}', values.get('mod_id', '')) or not re.fullmatch(r'[0-9][A-Za-z0-9._+-]{0,63}', values.get('mod_version', '')):
        raise ValueError('Missing or unsafe mod_id/mod_version in gradle.properties')
    return values


def candidate_jar(repo, build_directory='build'):
    values = artifact_identity(repo)
    return (Path(repo)/build_directory/'libs'/f'{values["mod_id"]}-{values["mod_version"]}.jar').resolve()
