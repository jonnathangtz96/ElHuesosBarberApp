package com.elhuesos.barberia;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class DetalleBarberoActivity extends AppCompatActivity {

    private TextView txtNombre, txtEspecialidades;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_barbero);

        txtNombre = findViewById(R.id.txtNombreBarberoDetalle);
        txtEspecialidades = findViewById(R.id.txtEspecialidadesBarbero);
        Button btnRegresar = findViewById(R.id.btnRegresarBarbero);

        // Recibir el nombre que enviamos desde HomeActivity
        String nombreRecibido = getIntent().getStringExtra("NOMBRE_BARBERO");
        txtNombre.setText(nombreRecibido);

        // Lógica para mostrar especialidades según el barbero
        mostrarInfoBarbero(nombreRecibido);

        btnRegresar.setOnClickListener(v -> finish());
    }

    private void mostrarInfoBarbero(String nombre) {
        switch (nombre) {
            case "Juan":
                txtEspecialidades.setText("• Corte Clásico\n• Afeitado Tradicional\n• Perfilado de Cejas");
                break;
            case "Pedro":
                txtEspecialidades.setText("• Fade / Degradados\n• Diseño de Barba\n• Colorimetría");
                break;
            case "Luis":
                txtEspecialidades.setText("• Cortes Modernos\n• Aplicación de Mascarillas\n• Hair Tattoo (Grecas)");
                break;
            default:
                txtEspecialidades.setText("Especialista en estilismo masculino.");
                break;
        }
    }
}