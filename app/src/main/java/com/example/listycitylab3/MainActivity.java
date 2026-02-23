package com.example.listycitylab3;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;

public class MainActivity extends AppCompatActivity implements AddCityFragment.AddCityDialogListener {

    private static final String TAG = "Firestore";

    private ArrayList<City> dataList;
    private ArrayAdapter<City> cityAdapter;

    private CollectionReference citiesRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dataList = new ArrayList<>();

        ListView cityList = findViewById(R.id.city_list);
        cityAdapter = new ArrayAdapter<City>(this, R.layout.content, dataList) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                if (convertView == null) {
                    convertView = LayoutInflater.from(getContext()).inflate(R.layout.content, parent, false);
                }
                City city = getItem(position);
                TextView textView = convertView.findViewById(R.id.content_view);
                textView.setText(city.toString());
                Button deleteBtn = convertView.findViewById(R.id.delete_button);
                deleteBtn.setOnClickListener(v ->
                        citiesRef.document(city.getCityName())
                                .delete()
                                .addOnSuccessListener(aVoid -> Log.d(TAG, city.getCityName() + " deleted"))
                                .addOnFailureListener(e -> Log.w(TAG, "Error deleting " + city.getCityName(), e))
                );
                return convertView;
            }
        };
        cityList.setAdapter(cityAdapter);

        // Initialize Firestore
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        citiesRef = db.collection("cities");

        // Real-time sync: whenever Firestore changes, update the list
        citiesRef.addSnapshotListener((querySnapshots, error) -> {
            if (error != null) {
                Log.w(TAG, "Listen failed", error);
                return;
            }
            if (querySnapshots == null) return;

            dataList.clear();
            for (QueryDocumentSnapshot doc : querySnapshots) {
                String name = doc.getString("name");
                String province = doc.getString("province");
                if (name != null && province != null) {
                    dataList.add(new City(name, province));
                }
            }
            cityAdapter.notifyDataSetChanged();
        });

        // Add city button
        Button addButton = findViewById(R.id.add_city_button);
        addButton.setOnClickListener(v ->
                new AddCityFragment().show(getSupportFragmentManager(), "ADD_CITY")
        );

        // Tap a city to edit it
        cityList.setOnItemClickListener((parent, view, position, id) -> {
            City city = dataList.get(position);
            AddCityFragment.newInstance(city)
                    .show(getSupportFragmentManager(), "EDIT_CITY");
        });

    }

    @Override
    public void onCityAdded(City city) {
        HashMap<String, String> data = new HashMap<>();
        data.put("name", city.getCityName());
        data.put("province", city.getProvince());

        citiesRef.document(city.getCityName())
                .set(data)
                .addOnSuccessListener(aVoid -> Log.d(TAG, city.getCityName() + " added"))
                .addOnFailureListener(e -> Log.w(TAG, "Error adding " + city.getCityName(), e));
    }

    @Override
    public void onCityEdited(City oldCity, City newCity) {
        // If the city name changed, remove the old document first
        if (!oldCity.getCityName().equals(newCity.getCityName())) {
            citiesRef.document(oldCity.getCityName()).delete();
        }

        HashMap<String, String> data = new HashMap<>();
        data.put("name", newCity.getCityName());
        data.put("province", newCity.getProvince());

        citiesRef.document(newCity.getCityName())
                .set(data)
                .addOnSuccessListener(aVoid -> Log.d(TAG, newCity.getCityName() + " updated"))
                .addOnFailureListener(e -> Log.w(TAG, "Error updating", e));
    }
}