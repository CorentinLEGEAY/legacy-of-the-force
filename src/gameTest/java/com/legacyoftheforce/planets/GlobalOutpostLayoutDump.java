package com.legacyoftheforce.planets;

/** CLI geometry export for the read-only region oracle; no Minecraft instance required. */
public final class GlobalOutpostLayoutDump {
    public static void main(String[] args) {
        if (args.length != 3) throw new IllegalArgumentException("Expected planet variant rotation");
        int variant = Integer.parseInt(args[1]), rotation = Integer.parseInt(args[2]);
        if (variant < 0 || variant > 2 || rotation < 0 || rotation > 3)
            throw new IllegalArgumentException("Variant or rotation outside the generated range");
        for (var cell : PlanetOutpostGeometry.build(args[0], variant, rotation))
            System.out.printf("%d,%d,%d,legacyoftheforce:%s%n", cell.x(), cell.y(), cell.z(), cell.material());
    }
    private GlobalOutpostLayoutDump() {}
}
