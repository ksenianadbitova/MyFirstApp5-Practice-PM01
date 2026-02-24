package com.example.myfirstapp;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class GalleryActivity extends AppCompatActivity {

    private RecyclerView rvGallery;
    private GalleryAdapter adapter;
    private List<GalleryItem> allItems; // Все элементы для фильтрации
    private EditText etFilter;
    private Button btnFilter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gallery);

        // Инициализация view элементов
        rvGallery = findViewById(R.id.rvGallery);
        etFilter = findViewById(R.id.etFilter);
        btnFilter = findViewById(R.id.btnFilter);

        // Настройка RecyclerView
        rvGallery.setLayoutManager(new LinearLayoutManager(this));

        // Загружаем все элементы из assets
        allItems = loadItemsFromAssets();

        // Создаем адаптер с загруженными данными
        adapter = new GalleryAdapter(this, allItems);
        rvGallery.setAdapter(adapter);

        // Обработчик кнопки фильтра
        btnFilter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String filterText = etFilter.getText().toString().toLowerCase();
                filterItems(filterText);
            }
        });
    }

    /**
     * Фильтрует список элементов по введенному тексту
     * @param filterText текст для фильтрации (в нижнем регистре)
     */
    private void filterItems(String filterText) {
        List<GalleryItem> filteredList = new ArrayList<>();

        if (filterText.isEmpty()) {
            // Если фильтр пустой, показываем все элементы
            filteredList.addAll(allItems);
        } else {
            // Фильтруем по заголовку (без учета регистра)
            for (GalleryItem item : allItems) {
                if (item.getTitle().toLowerCase().contains(filterText)) {
                    filteredList.add(item);
                }
            }
        }

        // Обновляем адаптер с отфильтрованным списком
        adapter.updateList(filteredList);
    }

    /**
     * Загружает данные из файла gallery.txt в папке assets
     * @return список объектов GalleryItem
     */
    private List<GalleryItem> loadItemsFromAssets() {
        List<GalleryItem> items = new ArrayList<>();
        try {
            // Открываем файл gallery.txt из assets
            InputStream is = getAssets().open("gallery.txt");
            BufferedReader reader = new BufferedReader(new InputStreamReader(is));

            String line;
            while ((line = reader.readLine()) != null) {
                // Разделяем строку по точке с запятой
                String[] parts = line.split(";");
                if (parts.length == 3) {
                    // Создаем объект GalleryItem и добавляем в список
                    items.add(new GalleryItem(parts[0], parts[1], parts[2]));
                }
            }
            reader.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return items;
    }
}