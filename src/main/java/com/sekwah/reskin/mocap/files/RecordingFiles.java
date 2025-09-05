package com.sekwah.reskin.mocap.files;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.MinecraftServer;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

public class RecordingFiles {
    
    public static final int RECORDING_VERSION = 1;
    
    public static class Writer {
        private final List<Byte> data = new ArrayList<>();
        
        public void addByte(int value) {
            data.add((byte) value);
        }
        
        public void addBoolean(boolean value) {
            data.add((byte) (value ? 1 : 0));
        }
        
        public void addFloat(float value) {
            ByteBuffer buffer = ByteBuffer.allocate(4);
            buffer.putFloat(value);
            byte[] bytes = buffer.array();
            for (byte b : bytes) {
                data.add(b);
            }
        }
        
        public void addDouble(double value) {
            ByteBuffer buffer = ByteBuffer.allocate(8);
            buffer.putDouble(value);
            byte[] bytes = buffer.array();
            for (byte b : bytes) {
                data.add(b);
            }
        }
        
        public void addInt(int value) {
            ByteBuffer buffer = ByteBuffer.allocate(4);
            buffer.putInt(value);
            byte[] bytes = buffer.array();
            for (byte b : bytes) {
                data.add(b);
            }
        }
        
        public byte[] toByteArray() {
            byte[] result = new byte[data.size()];
            for (int i = 0; i < data.size(); i++) {
                result[i] = data.get(i);
            }
            return result;
        }
        
        public boolean saveToFile(MinecraftServer server, String fileName) {
            try {
                File recordingsDir = new File(server.getServerDirectory(), "recordings");
                if (!recordingsDir.exists()) {
                    recordingsDir.mkdirs();
                }
                
                File file = new File(recordingsDir, fileName + ".mocap");
                CompoundTag tag = new CompoundTag();
                tag.putByteArray("data", toByteArray());
                tag.putInt("version", RECORDING_VERSION);
                
                NbtIo.writeCompressed(tag, file);
                return true;
            } catch (IOException e) {
                e.printStackTrace();
                return false;
            }
        }
    }
    
    public static class Reader {
        private final byte[] data;
        private int position = 0;
        
        public Reader(byte[] data) {
            this.data = data;
        }
        
        public static Reader fromFile(MinecraftServer server, String fileName) {
            try {
                File recordingsDir = new File(server.getServerDirectory(), "recordings");
                File file = new File(recordingsDir, fileName + ".mocap");
                
                if (!file.exists()) {
                    return null;
                }
                
                CompoundTag tag = NbtIo.readCompressed(file);
                byte[] data = tag.getByteArray("data");
                return new Reader(data);
            } catch (IOException e) {
                e.printStackTrace();
                return null;
            }
        }
        
        public boolean hasMore() {
            return position < data.length;
        }
        
        public byte readByte() {
            if (position >= data.length) return 0;
            return data[position++];
        }
        
        public boolean readBoolean() {
            return readByte() != 0;
        }
        
        public float readFloat() {
            if (position + 4 > data.length) return 0;
            ByteBuffer buffer = ByteBuffer.wrap(data, position, 4);
            position += 4;
            return buffer.getFloat();
        }
        
        public double readDouble() {
            if (position + 8 > data.length) return 0;
            ByteBuffer buffer = ByteBuffer.wrap(data, position, 8);
            position += 8;
            return buffer.getDouble();
        }
        
        public int readInt() {
            if (position + 4 > data.length) return 0;
            ByteBuffer buffer = ByteBuffer.wrap(data, position, 4);
            position += 4;
            return buffer.getInt();
        }
    }
    
    public static class DummyReader extends Reader {
        public static final Reader READER = new DummyReader();
        
        public DummyReader() {
            super(new byte[0]);
        }
    }
} 