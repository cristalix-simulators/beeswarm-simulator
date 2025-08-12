package dev.matswuuu.beeswarm.bubble;

import dev.xdark.clientapi.render.BufferBuilder;
import dev.xdark.clientapi.render.DefaultVertexFormats;
import dev.xdark.clientapi.render.Tessellator;
import gg.cristalix.enginex.Enginex;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GeodesicDome {

    private static final List<float[]> vertices = new ArrayList<>();
    private static final List<int[]> triangles = new ArrayList<>();
    private static final Map<Long, Integer> middlePointIndexCache = new HashMap<>();

    static  {
        final float t = (float) ((1 + Math.sqrt(5)) / 2D);

        addVertex(-1, t, 0);
        addVertex(1, t, 0);
        addVertex(-1, -t, 0);
        addVertex(1, -t, 0);

        addVertex(0, -1, t);
        addVertex(0, 1, t);
        addVertex(0, -1, -t);
        addVertex(0, 1, -t);

        addVertex(t, 0, -1);
        addVertex(t, 0, 1);
        addVertex(-t, 0, -1);
        addVertex(-t, 0, 1);

        // Create 20 triangles of the icosahedron
        int[][] faces = {
                {0, 11, 5}, {0, 5, 1}, {0, 1, 7}, {0, 7, 10}, {0, 10, 11},
                {1, 5, 9}, {5, 11, 4}, {11, 10, 2}, {10, 7, 6}, {7, 1, 8},
                {3, 9, 4}, {3, 4, 2}, {3, 2, 6}, {3, 6, 8}, {3, 8, 9},
                {4, 9, 5}, {2, 4, 11}, {6, 2, 10}, {8, 6, 7}, {9, 8, 1}
        };

        int recursionLevel = 1;
        for (int[] face : faces) {
            subdivide(face[0], face[1], face[2], recursionLevel);
        }
    }

    private static int addVertex(float x, float y, float z) {
        float length = (float) Math.sqrt(x * x + y * y + z * z);
        float[] v = new float[]{x / length, y / length, z / length};

        if (v[2] < -0.3) v[2] = 0.0f; // Half

        // Re-normalize after z-clamp
        float len = (float) Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
        v[0] /= len;
        v[1] /= len;
        v[2] /= len;

        vertices.add(v);
        return vertices.size() - 1;
    }

    private static int getMiddlePoint(int p1, int p2) {
        long smaller = Math.min(p1, p2);
        long greater = Math.max(p1, p2);
        long key = (smaller << 32) + greater;

        if (middlePointIndexCache.containsKey(key)) {
            return middlePointIndexCache.get(key);
        }

        float[] point1 = vertices.get(p1);
        float[] point2 = vertices.get(p2);
        float[] middle = {
                (point1[0] + point2[0]) / 2.0f,
                (point1[1] + point2[1]) / 2.0f,
                (point1[2] + point2[2]) / 2.0f
        };
        int i = addVertex(middle[0], middle[1], middle[2]);
        middlePointIndexCache.put(key, i);
        return i;
    }

    private static void subdivide(int p1, int p2, int p3, int depth) {
        if (depth == 0) {
            triangles.add(new int[]{p1, p2, p3});
            return;
        }

        int a = getMiddlePoint(p1, p2);
        int b = getMiddlePoint(p2, p3);
        int c = getMiddlePoint(p3, p1);

        subdivide(p1, a, c, depth - 1);
        subdivide(p2, b, a, depth - 1);
        subdivide(p3, c, b, depth - 1);
        subdivide(a, b, c, depth - 1);
    }

    public static void draw(float radius) {
        Tessellator tessellator = Enginex.getTessellator();
        BufferBuilder buffer = tessellator.getBufferBuilder();

        buffer.begin(GL11.GL_TRIANGLES, DefaultVertexFormats.POSITION_NORMAL);

        for (int[] tri : triangles) {
            for (int idx : tri) {
                float[] v = vertices.get(idx);
                buffer.pos(v[0] * radius, v[1] * radius, v[2] * radius)
                        .normal(v[0], v[1], v[2])
                        .endVertex();
            }
        }

        tessellator.draw();
    }

}
