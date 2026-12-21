package com.quiz.storage;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

/** Lưu dữ liệu bằng cơ chế Serializable của Java. */
public class FileStorage implements Storage {
	
    @Override
    public void save(Serializable data, String path) throws IOException {
        File file = new File(path);
        File parent = file.getParentFile();
        if (parent != null) {
            parent.mkdirs();
        }
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(data);
        }
    }
    
    @Override
    @SuppressWarnings("unchecked")
    public <T> T load(String path) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(path))) {
            return (T) in.readObject();
        }
    }

    @Override
    public boolean exists(String path) {
        return new File(path).exists();
    }
}
