package com.elhuesos.barberia;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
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
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminActivity extends AppCompatActivity {

    private TextView txtVentasTotales, txtCitasContador;
    private DatabaseReference baseDeDatos;
    private RecyclerView contenedorCitas;
    private AdaptadorCitas adaptador;
    private List<Map<String, Object>> listaDeCitas;
    private String fechaFiltroActual = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        baseDeDatos = FirebaseDatabase.getInstance().getReference();

        txtVentasTotales = findViewById(R.id.txtVentasTotal);
        txtCitasContador = findViewById(R.id.txtCitasActivas);
        contenedorCitas = findViewById(R.id.rvCitasAdmin);

        Button btnManual = findViewById(R.id.btnNuevaCitaAdmin);
        Button btnGestionar = findViewById(R.id.btnGestionarCatalogo);
        Button btnIrOfertas = findViewById(R.id.btnIrGestionOfertas); // Botón nuevo
        Button btnReiniciar = findViewById(R.id.btnReiniciarGanancias);
        Button btnFiltrar = findViewById(R.id.btnFiltrarCitas);

        contenedorCitas.setLayoutManager(new LinearLayoutManager(this));
        listaDeCitas = new ArrayList<>();

        adaptador = new AdaptadorCitas(listaDeCitas, new AdaptadorCitas.AlDarClicEnCita() {
            @Override
            public void finalizar(String id, String barbero, double precio) {
                finalizarCita(id, barbero, precio);
            }

            @Override
            public void cancelar(String id) {
                cancelarCita(id);
            }
        });
        contenedorCitas.setAdapter(adaptador);

        // --- CLICS ---

        btnManual.setOnClickListener(v -> {
            Intent intent = new Intent(this, AgendarCitaActivity.class);
            intent.putExtra("esAdmin", true);
            startActivity(intent);
        });

        btnGestionar.setOnClickListener(v -> {
            startActivity(new Intent(this, GestionCatalogoActivity.class));
        });

        // Lógica para el botón de ofertas
        btnIrOfertas.setOnClickListener(v -> {
            startActivity(new Intent(this, GestionOfertasActivity.class));
        });

        btnReiniciar.setOnClickListener(v -> {
            baseDeDatos.child("Ventas").removeValue().addOnSuccessListener(aVoid ->
                    Toast.makeText(this, "Caja Reiniciada", Toast.LENGTH_SHORT).show());
        });

        btnFiltrar.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, day) -> {
                fechaFiltroActual = day + "/" + (month + 1) + "/" + year;
                btnFiltrar.setText("DÍA: " + fechaFiltroActual);
                obtenerCitasPendientes(fechaFiltroActual);
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });

        obtenerCitasPendientes("");
        obtenerGananciasTotales();
    }

    private void obtenerCitasPendientes(String fechaFiltro) {
        baseDeDatos.child("Citas").orderByChild("estado").equalTo("Pendiente")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        listaDeCitas.clear();
                        for (DataSnapshot datos : snapshot.getChildren()) {
                            Map<String, Object> cita = (Map<String, Object>) datos.getValue();
                            if (cita != null) {
                                String fechaCita = (String) cita.get("fecha");
                                if (fechaFiltro.isEmpty() || fechaCita.equals(fechaFiltro)) {
                                    cita.put("id", datos.getKey());
                                    listaDeCitas.add(cita);
                                }
                            }
                        }
                        adaptador.notifyDataSetChanged();
                        txtCitasContador.setText(String.valueOf(listaDeCitas.size()));
                    }
                    @Override public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void obtenerGananciasTotales() {
        baseDeDatos.child("Ventas").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                double acumulado = 0;
                for (DataSnapshot datos : snapshot.getChildren()) {
                    Double monto = datos.child("monto").getValue(Double.class);
                    if (monto != null) acumulado += monto;
                }
                txtVentasTotales.setText("$" + acumulado);
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    public void finalizarCita(String idCita, String barbero, double monto) {
        String idVenta = baseDeDatos.child("Ventas").push().getKey();
        Map<String, Object> nuevaVenta = new HashMap<>();
        nuevaVenta.put("barbero", barbero);
        nuevaVenta.put("monto", monto);
        nuevaVenta.put("fecha", System.currentTimeMillis());

        if (idVenta != null) {
            baseDeDatos.child("Ventas").child(idVenta).setValue(nuevaVenta);
        }

        baseDeDatos.child("Citas").child(idCita).child("estado").setValue("Finalizada")
                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Venta Exitosa", Toast.LENGTH_SHORT).show());
    }

    public void cancelarCita(String idCita) {
        baseDeDatos.child("Citas").child(idCita).removeValue()
                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Cita Cancelada", Toast.LENGTH_SHORT).show());
    }
}