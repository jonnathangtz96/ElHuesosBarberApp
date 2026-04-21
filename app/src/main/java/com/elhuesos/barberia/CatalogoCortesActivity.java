package com.elhuesos.barberia;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CatalogoCortesActivity extends AppCompatActivity {

    private RecyclerView rvLista;
    private AdaptadorCliente adaptador;
    private List<Map<String, Object>> listaServicios;
    private DatabaseReference db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_catalogo_cortes);

        // Referencia a Firebase
        db = FirebaseDatabase.getInstance().getReference("Catalogo");

        // Configuración de la lista (RecyclerView)
        rvLista = findViewById(R.id.rvListaServicios);
        rvLista.setLayoutManager(new LinearLayoutManager(this));
        listaServicios = new ArrayList<>();
        adaptador = new AdaptadorCliente(listaServicios);
        rvLista.setAdapter(adaptador);

        // Botón Regresar
        Button btnRegresar = findViewById(R.id.btnRegresarCatalogo);
        btnRegresar.setOnClickListener(v -> finish());

        obtenerDatosDelCatalogo();
    }

    private void obtenerDatosDelCatalogo() {
        db.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                listaServicios.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    Map<String, Object> item = (Map<String, Object>) ds.getValue();
                    if (item != null) {
                        listaServicios.add(item);
                    }
                }
                adaptador.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    class AdaptadorCliente extends RecyclerView.Adapter<AdaptadorCliente.ViewHolder> {
        List<Map<String, Object>> mLista;

        AdaptadorCliente(List<Map<String, Object>> lista) {
            this.mLista = lista;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_catalogo, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Map<String, Object> item = mLista.get(position);

            holder.tNom.setText(String.valueOf(item.get("nombre")));
            holder.tPre.setText("$" + String.valueOf(item.get("precio")));

            holder.btnE.setVisibility(View.GONE);
            holder.btnD.setVisibility(View.GONE);
        }

        @Override
        public int getItemCount() {
            return mLista.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tNom, tPre;
            ImageButton btnE, btnD;

            ViewHolder(View v) {
                super(v);
                tNom = v.findViewById(R.id.txtNombreItem);
                tPre = v.findViewById(R.id.txtPrecioItem);
                btnE = v.findViewById(R.id.btnEditarItem);
                btnD = v.findViewById(R.id.btnBorrarItem);
            }
        }
    }
}