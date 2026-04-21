package com.elhuesos.barberia;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

public class MisCitasActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private AdaptadorCitas adaptador;
    private List<Cita> listaCitas;
    private DatabaseReference db;
    private String idUsuarioActual = "";
    private Button btnRegresar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mis_citas);

        // 1. Verificar sesión activa
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            idUsuarioActual = FirebaseAuth.getInstance().getCurrentUser().getUid();
        } else {
            finish(); // Si no hay usuario, cerramos para evitar crash
            return;
        }

        // 2. Configurar Firebase y RecyclerView
        db = FirebaseDatabase.getInstance().getReference("Citas");
        recyclerView = findViewById(R.id.rvMisCitas);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        listaCitas = new ArrayList<>();
        adaptador = new AdaptadorCitas(listaCitas);
        recyclerView.setAdapter(adaptador);

        // 3. Configurar Botón Regresar
        btnRegresar = findViewById(R.id.btnRegresarCitas);
        btnRegresar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // Cierra la actividad actual y vuelve a la anterior
            }
        });

        obtenerCitasCliente();
    }

    private void obtenerCitasCliente() {
        // Consultamos solo las citas que pertenezcan al usuario logueado
        Query consulta = db.orderByChild("idUsuario").equalTo(idUsuarioActual);

        consulta.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                listaCitas.clear();
                if (snapshot.exists()) {
                    for (DataSnapshot ds : snapshot.getChildren()) {
                        try {
                            Cita cita = ds.getValue(Cita.class);
                            if (cita != null) {
                                // Guardamos el ID por si luego quieres borrar o editar
                                cita.setId(ds.getKey());
                                listaCitas.add(cita);
                            }
                        } catch (Exception e) {
                            // Si una cita vieja tiene formato distinto, la ignoramos para que no truene
                        }
                    }
                }
                adaptador.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MisCitasActivity.this, "Error de base de datos", Toast.LENGTH_SHORT).show();
            }
        });
    }

    class AdaptadorCitas extends RecyclerView.Adapter<AdaptadorCitas.ViewHolder> {
        private List<Cita> citas;
        public AdaptadorCitas(List<Cita> citas) { this.citas = citas; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cita_cliente, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Cita c = citas.get(position);

            // Validaciones para evitar NullPointerException
            String servicio = (c.getServicio() != null) ? c.getServicio() : "Servicio sin nombre";
            String fecha = (c.getFecha() != null) ? c.getFecha() : "--/--/--";
            String hora = (c.getHora() != null) ? c.getHora() : "--:--";
            String barbero = (c.getBarbero() != null) ? c.getBarbero() : "No asignado";

            holder.txtServicio.setText(servicio);
            holder.txtFechaHora.setText(fecha + " - " + hora);
            holder.txtBarbero.setText("Barbero: " + barbero);
        }

        @Override
        public int getItemCount() { return citas.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView txtServicio, txtFechaHora, txtBarbero;
            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                txtServicio = itemView.findViewById(R.id.txtServicioCita);
                txtFechaHora = itemView.findViewById(R.id.txtFechaHoraCita);
                txtBarbero = itemView.findViewById(R.id.txtBarberoCita);
            }
        }
    }
}