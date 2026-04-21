package com.elhuesos.barberia;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class HomeActivity extends AppCompatActivity {

    private TextView textoBienvenida;
    private FirebaseAuth autenticacion;
    private DatabaseReference referenciaBaseDatos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // 1. Inicializar Firebase
        autenticacion = FirebaseAuth.getInstance();

        if (autenticacion.getCurrentUser() != null) {
            String idUsuario = autenticacion.getCurrentUser().getUid();
            referenciaBaseDatos = FirebaseDatabase.getInstance().getReference().child("Usuarios").child(idUsuario);
            obtenerInformacionUsuario();
        }

        // 2. Vincular vistas
        textoBienvenida = findViewById(R.id.textoBienvenida);

        LinearLayout botonCita = findViewById(R.id.btnRegistrarCita);
        LinearLayout botonCatalogo = findViewById(R.id.btnCatalogo);
        LinearLayout botonOfertas = findViewById(R.id.btnOfertas);

        LinearLayout contenedorBarbero1 = findViewById(R.id.barbero1);
        LinearLayout contenedorBarbero2 = findViewById(R.id.barbero2);
        LinearLayout contenedorBarbero3 = findViewById(R.id.barbero3);

        // 3. Configurar clics
        botonCita.setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, AgendarCitaActivity.class)));
        botonCatalogo.setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, CatalogoCortesActivity.class)));
        botonOfertas.setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, OfertasActivity.class)));

        contenedorBarbero1.setOnClickListener(v -> abrirDetalleBarbero("Juan"));
        contenedorBarbero2.setOnClickListener(v -> abrirDetalleBarbero("Pedro"));
        contenedorBarbero3.setOnClickListener(v -> abrirDetalleBarbero("Luis"));

        // 4. Barra de Navegación inferior
        findViewById(R.id.navHome).setOnClickListener(v -> recreate());

        // --- AQUÍ ESTÁ EL CAMBIO ---
        // Quitamos el Toast y ponemos el Intent para abrir MisCitasActivity
        findViewById(R.id.navCitas).setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, MisCitasActivity.class));
        });

        findViewById(R.id.navPerfil).setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, PerfilActivity.class));
        });
    }

    private void obtenerInformacionUsuario() {
        referenciaBaseDatos.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists() && snapshot.hasChild("nombre")) {
                    String nombreUsuario = snapshot.child("nombre").getValue().toString();
                    textoBienvenida.setText("¡Bienvenido de nuevo, " + nombreUsuario + "!");
                } else {
                    textoBienvenida.setText("¡Bienvenido a El Huesos!");
                }
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void abrirDetalleBarbero(String nombreBarbero) {
        Intent intento = new Intent(HomeActivity.this, DetalleBarberoActivity.class);
        intento.putExtra("NOMBRE_BARBERO", nombreBarbero);
        startActivity(intento);
    }
}