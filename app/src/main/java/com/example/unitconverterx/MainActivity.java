package com.example.unitconverterx;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    EditText inputValue;
    TextView outputValue;
    Button btnConvert;
    Spinner spinnerInput, spinnerOutput;
    ImageView iconCategory, iconSwap, infoIcn;
    String selectedUnit = "Length";

    Map<String, Map<String, Double>> unitMap = new HashMap<>();
    List<String> currentUnits = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Set status bar color
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.setStatusBarColor(getResources().getColor(android.R.color.white));
        }

        inputValue = findViewById(R.id.inputValue);
        outputValue = findViewById(R.id.outputValue);
        btnConvert = findViewById(R.id.btnConvert);
        spinnerInput = findViewById(R.id.spinnerInputUnit);
        spinnerOutput = findViewById(R.id.spinnerOutputUnit);
        iconCategory = findViewById(R.id.iconCategory); // Left icon
        iconSwap = findViewById(R.id.iconSwap); // Right icon (optional)
        infoIcn = findViewById(R.id.infoIcon);

        infoIcn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                startActivity(new Intent(MainActivity.this, InfoActivity.class));

            }
        });

        setupUnits();
        loadUnits(selectedUnit); // default

        // Category selection popup
        iconCategory.setOnClickListener(v -> showCategoryDialog());

        btnConvert.setOnClickListener(v -> performConversion());

        // Optional: swap input/output units
        iconSwap.setOnClickListener(v -> {
            int inputPos = spinnerInput.getSelectedItemPosition();
            int outputPos = spinnerOutput.getSelectedItemPosition();
            spinnerInput.setSelection(outputPos);
            spinnerOutput.setSelection(inputPos);
        });
    }

    private void setupUnits() {
        // Length
        Map<String, Double> length = new HashMap<>();
        length.put("Meter", 1.0);
        length.put("Kilometer", 1000.0);
        length.put("Centimeter", 0.01);
        length.put("Millimeter", 0.001);
        length.put("Inch", 0.0254);
        length.put("Foot", 0.3048);
        length.put("Yard", 0.9144);
        length.put("Mile", 1609.34);
        unitMap.put("Length", length);

        // Weight
        Map<String, Double> weight = new HashMap<>();
        weight.put("Kilogram", 1.0);
        weight.put("Gram", 0.001);
        weight.put("Milligram", 0.000001);
        weight.put("Pound", 0.453592);
        weight.put("Ounce", 0.0283495);
        unitMap.put("Weight", weight);

        // Volume
        Map<String, Double> volume = new HashMap<>();
        volume.put("Liter", 1.0);
        volume.put("Milliliter", 0.001);
        volume.put("Cubic meter", 1000.0);
        unitMap.put("Volume", volume);

        // Temperature
        Map<String, Double> temperature = new HashMap<>();
        temperature.put("Celsius", 1.0);
        temperature.put("Fahrenheit", 1.0);
        temperature.put("Kelvin", 1.0);
        unitMap.put("Temperature", temperature);

        // Time
        Map<String, Double> time = new HashMap<>();
        time.put("Second", 1.0);
        time.put("Minute", 60.0);
        time.put("Hour", 3600.0);
        time.put("Day", 86400.0);
        unitMap.put("Time", time);
    }

    private void loadUnits(String category) {
        currentUnits.clear();
        currentUnits.addAll(unitMap.get(category).keySet());
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, currentUnits);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerInput.setAdapter(adapter);
        spinnerOutput.setAdapter(adapter);
    }

    private void showCategoryDialog() {
        String[] categories = {"Length", "Weight", "Volume", "Temperature", "Time"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Unit Category")
                .setItems(categories, (dialog, which) -> {
                    selectedUnit = categories[which];
                    loadUnits(selectedUnit);
                    outputValue.setText(""); // clear previous result
                }).show();
    }

    private void performConversion() {
        String inputStr = inputValue.getText().toString();
        if(inputStr.isEmpty()){
            Toast.makeText(this, "Enter a value!", Toast.LENGTH_SHORT).show();
            return;
        }

        double input = Double.parseDouble(inputStr);
        String fromUnit = spinnerInput.getSelectedItem().toString();
        String toUnit = spinnerOutput.getSelectedItem().toString();
        double result;

        if(!selectedUnit.equals("Temperature")){
            double base = input * unitMap.get(selectedUnit).get(fromUnit);
            result = base / unitMap.get(selectedUnit).get(toUnit);
        } else {
            result = convertTemperature(input, fromUnit, toUnit);
        }

        outputValue.setText(String.format("%.2f", result));
        outputValue.animate().alpha(1f).setDuration(500);
    }

    private double convertTemperature(double val, String from, String to){
        double celsius;
        switch(from){
            case "Celsius": celsius = val; break;
            case "Fahrenheit": celsius = (val-32)*5/9; break;
            case "Kelvin": celsius = val-273.15; break;
            default: celsius = val;
        }

        switch(to){
            case "Celsius": return celsius;
            case "Fahrenheit": return (celsius*9/5)+32;
            case "Kelvin": return celsius+273.15;
            default: return celsius;
        }
    }
}
