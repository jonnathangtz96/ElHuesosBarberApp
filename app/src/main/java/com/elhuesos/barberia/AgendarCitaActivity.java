package com.elhuesos.barberia;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AgendarCitaActivity extends AppCompatActivity {

    private RadioGroup grupoBarberos, grupoHoras;
    private CalendarView calendario;
    private Spinner spinnerCorte, spinnerBarba;
    private EditText etNombreClienteManual;
    private DatabaseReference db;
    private FirebaseAuth mAuth;

    private String barberoSeleccionado = "";
    private String fechaSeleccionada = "";
    private String horaSeleccionada = "";
    private boolean esAdmin = false;

    private List<String> nombresCortes = new ArrayList<>();
    private List<Double> preciosCortes = new ArrayList<>();

    private final String[] todosLosHorarios = {"10:00", "10:30", "11:00", "11:30", "12:00", "12:30", "13:00", "13:30", "16:00", "16:30", "17:00", "17:30", "18:00"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agendar_cita);

        esAdmin = getIntent().getBooleanExtra("esAdmin", false);
        db = FirebaseDatabase.getInstance().getReference();
        mAuth = FirebaseAuth.getInstance();

        grupoBarberos = findViewById(R.id.grupoBarberos);
        grupoHoras = findViewById(R.id.grupoHoras);
        calendario = findViewById(R.id.calendarioCitas);
        spinnerCorte = findViewById(R.id.spinnerCorte);
        spinnerBarba = findViewById(R.id.spinnerBarba);
        etNombreClienteManual = findViewById(R.id.etNombreClienteManual);
        Button btnConfirmar = findViewById(R.id.btnConfirmarReserva);
        Button btnRegresar = findViewById(R.id.btnRegresarAgendar); // Referencia nueva

        if (esAdmin) etNombreClienteManual.setVisibility(View.VISIBLE);

        configurarCalendario();
        cargarBarberos();
        cargarCatalogoFirebase();

        calendario.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            fechaSeleccionada = dayOfMonth + "/" + (month + 1) + "/" + year;
            verificarDisponibilidad();
        });

        btnConfirmar.setOnClickListener(v -> guardarCita());

        // Acción del botón regresar
        btnRegresar.setOnClickListener(v -> finish());
    }

    private void cargarCatalogoFirebase() {
        db.child("Catalogo").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                nombresCortes.clear();
                preciosCortes.clear();
                nombresCortes.add("Ninguno");
                preciosCortes.add(0.0);

                for (DataSnapshot ds : snapshot.getChildren()) {
                    String nombre = ds.child("nombre").getValue(String.class);
                    Double precio = ds.child("precio").getValue(Double.class);
                    nombresCortes.add(nombre + " ($" + precio + ")");
                    preciosCortes.add(precio);
                }

                ArrayAdapter<String> adapter = new ArrayAdapter<>(AgendarCitaActivity.this,
                        android.R.layout.simple_spinner_item, nombresCortes);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

                spinnerCorte.setAdapter(adapter);
                spinnerBarba.setAdapter(adapter);
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void configurarCalendario() {
        Calendar c = Calendar.getInstance();
        calendario.setMinDate(c.getTimeInMillis());
        c.add(Calendar.DAY_OF_MONTH, 60);
        calendario.setMaxDate(c.getTimeInMillis());

        Calendar hoy = Calendar.getInstance();
        fechaSeleccionada = hoy.get(Calendar.DAY_OF_MONTH) + "/" + (hoy.get(Calendar.MONTH) + 1) + "/" + hoy.get(Calendar.YEAR);
    }

    private void cargarBarberos() {
        String[] barberos = {"Juan", "Pedro", "Luis"};
        for (String b : barberos) {
            RadioButton rb = new RadioButton(this);
            rb.setText(b);
            rb.setTextColor(getResources().getColor(android.R.color.white));
            rb.setPadding(30, 10, 30, 10);
            rb.setOnClickListener(v -> {
                barberoSeleccionado = b;
                verificarDisponibilidad();
            });
            grupoBarberos.addView(rb);
        }
    }

    private void verificarDisponibilidad() {
        if (barberoSeleccionado.isEmpty() || fechaSeleccionada.isEmpty()) return;
        db.child("Citas").orderByChild("barbero").equalTo(barberoSeleccionado)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        List<String> ocupadas = new ArrayList<>();
                        for (DataSnapshot ds : snapshot.getChildren()) {
                            if (fechaSeleccionada.equals(ds.child("fecha").getValue(String.class))) {
                                String h = ds.child("hora").getValue(String.class);
                                Boolean d = ds.child("esDoble").getValue(Boolean.class);
                                ocupadas.add(h);
                                if (d != null && d) {
                                    String sig = obtenerSiguienteHora(h);
                                    if (!sig.equals("FIN")) ocupadas.add(sig);
                                }
                            }
                        }
                        pintarHorariosDisponibles(ocupadas);
                    }
                    @Override public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void pintarHorariosDisponibles(List<String> ocupadas) {
        grupoHoras.removeAllViews();
        boolean requiereDoble = spinnerCorte.getSelectedItemPosition() > 0 && spinnerBarba.getSelectedItemPosition() > 0;

        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
        String horaActualSistema = sdf.format(new Date());

        Calendar calHoy = Calendar.getInstance();
        String fechaHoyString = calHoy.get(Calendar.DAY_OF_MONTH) + "/" + (calHoy.get(Calendar.MONTH) + 1) + "/" + calHoy.get(Calendar.YEAR);
        boolean esHoy = fechaSeleccionada.equals(fechaHoyString);

        for (String horaActualLista : todosLosHorarios) {
            boolean yaPaso = false;
            if (esHoy) {
                if (horaActualLista.compareTo(horaActualSistema) <= 0) {
                    yaPaso = true;
                }
            }

            boolean estaLibre = !ocupadas.contains(horaActualLista);
            boolean siguienteLibre = true;
            if (requiereDoble) {
                String siguiente = obtenerSiguienteHora(horaActualLista);
                siguienteLibre = !siguiente.equals("FIN") && !ocupadas.contains(siguiente);
            }

            if (!yaPaso && estaLibre && siguienteLibre) {
                RadioButton rb = new RadioButton(this);
                rb.setText(horaActualLista);
                rb.setTextColor(getResources().getColor(android.R.color.white));
                rb.setPadding(20, 10, 20, 10);
                rb.setOnClickListener(v -> horaSeleccionada = horaActualLista);
                grupoHoras.addView(rb);
            }
        }
    }

    private String obtenerSiguienteHora(String h) {
        for (int i = 0; i < todosLosHorarios.length - 1; i++) {
            if (todosLosHorarios[i].equals(h)) return todosLosHorarios[i+1];
        }
        return "FIN";
    }

    private void guardarCita() {
        String nombreCliente = esAdmin ? etNombreClienteManual.getText().toString().trim() : "Cliente App";
        int posCorte = spinnerCorte.getSelectedItemPosition();
        int posBarba = spinnerBarba.getSelectedItemPosition();

        if (posCorte == 0 && posBarba == 0) {
            Toast.makeText(this, "Selecciona al menos un servicio", Toast.LENGTH_SHORT).show();
            return;
        }

        if (barberoSeleccionado.isEmpty() || fechaSeleccionada.isEmpty() || horaSeleccionada.isEmpty()) {
            Toast.makeText(this, "Faltan datos por seleccionar", Toast.LENGTH_SHORT).show();
            return;
        }

        String idUsuario = "";
        if (mAuth.getCurrentUser() != null) {
            idUsuario = mAuth.getCurrentUser().getUid();
        }

        double pCorte = preciosCortes.get(posCorte);
        double pBarba = preciosCortes.get(posBarba);
        double precioTotal = pCorte + pBarba;

        boolean esDoble = (posCorte > 0 && posBarba > 0);
        String idCita = db.child("Citas").push().getKey();

        Map<String, Object> cita = new HashMap<>();
        cita.put("idUsuario", idUsuario);
        cita.put("cliente", nombreCliente);
        cita.put("barbero", barberoSeleccionado);
        cita.put("fecha", fechaSeleccionada);
        cita.put("hora", horaSeleccionada);
        cita.put("precio", precioTotal);
        cita.put("esDoble", esDoble);
        cita.put("estado", "Pendiente");

        String servNom = "";
        if(posCorte > 0) servNom += nombresCortes.get(posCorte);
        if(posCorte > 0 && posBarba > 0) servNom += " + ";
        if(posBarba > 0) servNom += nombresCortes.get(posBarba);
        cita.put("servicio", servNom);

        if (idCita != null) {
            db.child("Citas").child(idCita).setValue(cita).addOnSuccessListener(aVoid -> {
                Toast.makeText(this, "¡Cita agendada!", Toast.LENGTH_SHORT).show();
                finish();
            });
        }
    }
}