package com.elhuesos.barberia;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GestionOfertasActivity extends AppCompatActivity {

    private EditText etOferta;
    private Button btnGuardar;
    private ListView lvOfertas;
    private DatabaseReference db;

    private List<Map<String, String>> listaOfertas;
    private AdaptadorOfertas adaptador;
    private String idOfertaSeleccionada = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gestion_ofertas);

        db = FirebaseDatabase.getInstance().getReference("Ofertas");

        etOferta = findViewById(R.id.etTextoOferta);
        lvOfertas = findViewById(R.id.lvOfertasAdmin);
        btnGuardar = findViewById(R.id.btnGuardarOferta);

        listaOfertas = new ArrayList<>();
        adaptador = new AdaptadorOfertas();
        lvOfertas.setAdapter(adaptador);

        obtenerOfertas();

        btnGuardar.setOnClickListener(v -> guardarOActualizar());
    }

    private void obtenerOfertas() {
        db.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                listaOfertas.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    String desc = ds.child("descripcion").getValue(String.class);
                    if (desc != null) {
                        Map<String, String> map = new HashMap<>();
                        map.put("id", ds.getKey());
                        map.put("descripcion", desc);
                        listaOfertas.add(map);
                    }
                }
                adaptador.notifyDataSetChanged();
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void guardarOActualizar() {
        String texto = etOferta.getText().toString().trim();
        if (texto.isEmpty()) {
            Toast.makeText(this, "Escribe el texto de la oferta", Toast.LENGTH_SHORT).show();
            return;
        }

        if (idOfertaSeleccionada.isEmpty()) {
            // NUEVA OFERTA
            db.push().child("descripcion").setValue(texto).addOnSuccessListener(aVoid -> {
                Toast.makeText(this, "Oferta publicada", Toast.LENGTH_SHORT).show();
                limpiar();
            });
        } else {
            // ACTUALIZAR EXISTENTE
            db.child(idOfertaSeleccionada).child("descripcion").setValue(texto).addOnSuccessListener(aVoid -> {
                Toast.makeText(this, "Oferta actualizada", Toast.LENGTH_SHORT).show();
                limpiar();
            });
        }
    }

    private void limpiar() {
        etOferta.setText("");
        idOfertaSeleccionada = "";
        btnGuardar.setText("PUBLICAR OFERTA");
        etOferta.clearFocus();
    }

    // ADAPTADOR INTERNO PARA USAR LOS ICONOS
    class AdaptadorOfertas extends BaseAdapter {
        @Override
        public int getCount() { return listaOfertas.size(); }
        @Override
        public Object getItem(int position) { return listaOfertas.get(position); }
        @Override
        public long getItemId(int position) { return position; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = getLayoutInflater().inflate(R.layout.item_oferta, parent, false);
            }

            TextView txtDesc = convertView.findViewById(R.id.txtDescripcionOferta);
            ImageButton btnEdit = convertView.findViewById(R.id.btnEditarOferta);
            ImageButton btnDel = convertView.findViewById(R.id.btnBorrarOferta);

            Map<String, String> item = listaOfertas.get(position);
            String id = item.get("id");
            String desc = item.get("descripcion");

            txtDesc.setText(desc);

            // BOTÓN LÁPIZ: Carga la oferta para editar
            btnEdit.setOnClickListener(v -> {
                etOferta.setText(desc);
                idOfertaSeleccionada = id;
                btnGuardar.setText("ACTUALIZAR OFERTA");
                etOferta.requestFocus();
            });

            // BOTÓN BOTE: Borra la oferta con confirmación
            btnDel.setOnClickListener(v -> {
                new AlertDialog.Builder(GestionOfertasActivity.this)
                        .setTitle("Eliminar Oferta")
                        .setMessage("¿Deseas borrar esta promoción?")
                        .setPositiveButton("Sí, borrar", (d, w) -> db.child(id).removeValue())
                        .setNegativeButton("No", null)
                        .show();
            });

            return convertView;
        }
    }
}