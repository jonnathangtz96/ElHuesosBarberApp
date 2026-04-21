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

public class GestionCatalogoActivity extends AppCompatActivity {

    private EditText edtNombre, edtPrecio;
    private Button btnGuardar;
    private ListView lvCatalogo;
    private DatabaseReference db;

    private List<Map<String, Object>> listaServicios;
    private AdaptadorPersonalizado adaptador;

    // CLAVE: Esta variable guarda el ID del servicio que estamos editando
    private String idServicioSeleccionado = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gestion_catalogo);

        // Referencia a la rama "Catalogo" en Firebase
        db = FirebaseDatabase.getInstance().getReference("Catalogo");

        edtNombre = findViewById(R.id.edtNombreCorte);
        edtPrecio = findViewById(R.id.edtPrecioCorte);
        btnGuardar = findViewById(R.id.btnGuardarCatalogo);
        lvCatalogo = findViewById(R.id.lvCatalogo);

        listaServicios = new ArrayList<>();
        adaptador = new AdaptadorPersonalizado();
        lvCatalogo.setAdapter(adaptador);

        obtenerCatalogoDeFirebase();

        btnGuardar.setOnClickListener(v -> guardarOActualizar());
    }

    private void obtenerCatalogoDeFirebase() {
        db.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                listaServicios.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    Map<String, Object> map = (Map<String, Object>) ds.getValue();
                    if (map != null) {
                        map.put("id", ds.getKey()); // Guardamos el ID de Firebase
                        listaServicios.add(map);
                    }
                }
                adaptador.notifyDataSetChanged();
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void guardarOActualizar() {
        String nombre = edtNombre.getText().toString().trim();
        String precioStr = edtPrecio.getText().toString().trim();

        if (nombre.isEmpty() || precioStr.isEmpty()) {
            Toast.makeText(this, "Completa los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        double precio = Double.parseDouble(precioStr);
        Map<String, Object> servicio = new HashMap<>();
        servicio.put("nombre", nombre);
        servicio.put("precio", precio);

        if (idServicioSeleccionado.isEmpty()) {
            // MODO CREAR: No hay ID seleccionado
            db.push().setValue(servicio).addOnSuccessListener(aVoid -> {
                Toast.makeText(this, "Guardado en catálogo", Toast.LENGTH_SHORT).show();
                limpiarFormulario();
            });
        } else {
            // MODO EDITAR: Usamos el ID que guardamos al dar clic en el lápiz
            db.child(idServicioSeleccionado).updateChildren(servicio).addOnSuccessListener(aVoid -> {
                Toast.makeText(this, "Servicio actualizado correctamente", Toast.LENGTH_SHORT).show();
                limpiarFormulario();
            });
        }
    }

    private void limpiarFormulario() {
        edtNombre.setText("");
        edtPrecio.setText("");
        idServicioSeleccionado = ""; // Resetear el ID para volver al modo "Guardar"
        btnGuardar.setText("GUARDAR EN CATÁLOGO");
        btnGuardar.setBackgroundTintList(null); // Vuelve al color original
        edtNombre.clearFocus();
    }

    // --- ADAPTADOR PERSONALIZADO PARA MANEJAR LOS BOTONES DE CADA FILA ---
    class AdaptadorPersonalizado extends BaseAdapter {
        @Override
        public int getCount() { return listaServicios.size(); }
        @Override
        public Object getItem(int position) { return listaServicios.get(position); }
        @Override
        public long getItemId(int position) { return position; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                // Inflamos el diseño de la fila (el que tiene el lápiz y bote)
                convertView = getLayoutInflater().inflate(R.layout.item_catalogo, parent, false);
            }

            TextView txtNom = convertView.findViewById(R.id.txtNombreItem);
            TextView txtPre = convertView.findViewById(R.id.txtPrecioItem);
            ImageButton btnEdit = convertView.findViewById(R.id.btnEditarItem);
            ImageButton btnDel = convertView.findViewById(R.id.btnBorrarItem);

            Map<String, Object> item = listaServicios.get(position);
            String id = (String) item.get("id");
            String nombre = (String) item.get("nombre");
            String precio = String.valueOf(item.get("precio"));

            txtNom.setText(nombre);
            txtPre.setText("$" + precio);

            // ACCIÓN: CLIC EN EL LÁPIZ (PARA MODIFICAR)
            btnEdit.setOnClickListener(v -> {
                // 1. Pasamos los datos de la lista a los EditText de arriba
                edtNombre.setText(nombre);
                edtPrecio.setText(precio);

                // 2. Guardamos el ID del servicio que queremos cambiar
                idServicioSeleccionado = id;

                // 3. Cambiamos el texto del botón para que el usuario sepa que está editando
                btnGuardar.setText("ACTUALIZAR SERVICIO");

                // 4. Enfocamos el primer campo para facilitar la escritura
                edtNombre.requestFocus();
            });

            // ACCIÓN: CLIC EN EL BOTE (PARA BORRAR)
            btnDel.setOnClickListener(v -> {
                new AlertDialog.Builder(GestionCatalogoActivity.this)
                        .setTitle("Eliminar Servicio")
                        .setMessage("¿Deseas quitar '" + nombre + "' del catálogo?")
                        .setPositiveButton("Eliminar", (d, w) -> db.child(id).removeValue())
                        .setNegativeButton("Cancelar", null)
                        .show();
            });

            return convertView;
        }
    }
}