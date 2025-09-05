package com.sekwah.reskin.client.model;

import de.javagl.obj.Obj;
import de.javagl.obj.ObjReader;
import de.javagl.obj.ObjUtils;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

@OnlyIn(Dist.CLIENT)
public class ClientModelCache {

    public static class LoadedObj {
        public final float[] positions; // xyz triplets
        public LoadedObj(float[] positions) { this.positions = positions; }
    }

    private static final Map<String, LoadedObj> CACHE = new ConcurrentHashMap<>();
    private static final Map<String, Boolean> LOADING = new ConcurrentHashMap<>();

    public static void put(String name, byte[] bytes) {
        if (LOADING.putIfAbsent(name, true) != null) return;
        CompletableFuture.runAsync(() -> {
            try (var in = new ByteArrayInputStream(bytes)) {
                Obj obj = ObjReader.read(in);
                obj = ObjUtils.triangulate(obj);
                int numTriangles = obj.getNumFaces();
                List<Float> data = new ArrayList<>(numTriangles * 9);
                for (int f = 0; f < obj.getNumFaces(); f++) {
                    var face = obj.getFace(f);
                    for (int i = 0; i < face.getNumVertices(); i++) {
                        int vIdx = face.getVertexIndex(i);
                        float x = obj.getVertex(vIdx).getX();
                        float y = obj.getVertex(vIdx).getY();
                        float z = obj.getVertex(vIdx).getZ();
                        data.add(x);
                        data.add(y);
                        data.add(z);
                    }
                }
                float[] arr = new float[data.size()];
                for (int i = 0; i < data.size(); i++) arr[i] = data.get(i);
                CACHE.put(name, new LoadedObj(arr));
            } catch (IOException e) {
                // ignore; leave absent
            } finally {
                LOADING.remove(name);
            }
        });
    }

    public static LoadedObj get(String name) {
        return CACHE.get(name);
    }
}

