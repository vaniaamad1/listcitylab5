package com.example.listycitylab3;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

public class AddCityFragment extends DialogFragment {

    interface AddCityDialogListener {
        void onCityAdded(City city);
        void onCityEdited(City oldCity, City newCity);
    }

    private AddCityDialogListener listener;

    public static AddCityFragment newInstance(City city) {
        AddCityFragment fragment = new AddCityFragment();
        Bundle args = new Bundle();
        args.putString("cityName", city.getCityName());
        args.putString("province", city.getProvince());
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof AddCityDialogListener) {
            listener = (AddCityDialogListener) context;
        } else {
            throw new RuntimeException(context + " must implement AddCityDialogListener");
        }
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        View view = LayoutInflater.from(getContext()).inflate(R.layout.fragment_add_city, null);
        EditText editCityName = view.findViewById(R.id.edit_city_name);
        EditText editProvince = view.findViewById(R.id.edit_province);

        Bundle args = getArguments();
        boolean isEdit = args != null;
        City oldCity = null;

        if (isEdit) {
            oldCity = new City(args.getString("cityName"), args.getString("province"));
            editCityName.setText(oldCity.getCityName());
            editProvince.setText(oldCity.getProvince());
        }

        City finalOldCity = oldCity;

        return new AlertDialog.Builder(getContext())
                .setTitle(isEdit ? "Edit City" : "Add City")
                .setView(view)
                .setNegativeButton("Cancel", null)
                .setPositiveButton(isEdit ? "Save" : "Add", (dialog, which) -> {
                    String name = editCityName.getText().toString().trim();
                    String province = editProvince.getText().toString().trim();
                    if (name.isEmpty() || province.isEmpty()) return;
                    City newCity = new City(name, province);
                    if (isEdit) {
                        listener.onCityEdited(finalOldCity, newCity);
                    } else {
                        listener.onCityAdded(newCity);
                    }
                })
                .create();
    }
}