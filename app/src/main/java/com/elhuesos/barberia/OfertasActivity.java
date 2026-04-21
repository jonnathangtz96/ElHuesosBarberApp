package com.elhuesos.barberia;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.view.View;
import android.view.ViewGroup;
import android.graphics.Color;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

public class OfertasActivity extends AppCompatActivity {

    private ListView lvOfertasCliente;
    private List<String> listaOfertas;
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ofertas);

        lvOfertasCliente = findViewById(R.id.lvOfertasCliente);
        listaOfertas = new ArrayList<>();

        // Adaptador con personalización de color de texto para que se vea bien en fondo negro
        adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, listaOfertas) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView text = (TextView) view.findViewById(android.R.id.text1);
                text.setTextColor(Color.WHITE);
                return view;
            }
        };
        lvOfertasCliente.setAdapter(adapter);

        // Configuración Botón Regresar
        Button btnRegresar = findViewById(R.id.btnRegresarOfertas);
        btnRegresar.setOnClickListener(v -> finish());

        DatabaseReference db = FirebaseDatabase.getInstance().getReference("Ofertas");
        db.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                listaOfertas.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    String desc = ds.child("descripcion").getValue(String.class);
                    if (desc != null) {
                        listaOfertas.add("🔥 " + desc);
                    }
                }
                adapter.notifyDataSetChanged();
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });
    }
}