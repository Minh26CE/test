package com.quiz.storage;

import java.io.IOException;
import java.io.Serializable;

/** Hợp đồng lưu / đọc dữ liệu. Có thể có nhiều cách cài đặt (file nhị phân, JSON...). */
public interface Storage {
    void save(Serializable data, String path) throws IOException;

    <T> T load(String path) throws IOException, ClassNotFoundException;

    boolean exists(String path);
}
