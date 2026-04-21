package com.elhuesos.barberia;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.Map;

public class AdaptadorCitas extends RecyclerView.Adapter<AdaptadorCitas.ViewHolderCita> {

    private List<Map<String, Object>> listaDeCitas;
    private AlDarClicEnCita listener;

    public interface AlDarClicEnCita {
        void finalizar(String id, String barbero, double precio);
        void cancelar(String id);
    }

    public AdaptadorCitas(List<Map<String, Object>> listaDeCitas, AlDarClicEnCita listener) {
        this.listaDeCitas = listaDeCitas;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolderCita onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // CAMBIO AQUÍ: Ahora inflamos tu archivo personalizado
        View vista = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cita_admin, parent, false);
        return new ViewHolderCita(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolderCita holder, int position) {
        Map<String, Object> cita = listaDeCitas.get(position);

        String idCita = (String) cita.get("id");
        String barbero = (String) cita.get("barbero");
        String hora = (String) cita.get("hora");
        String servicio = (String) cita.get("servicio");

        // El precio lo obtenemos si existe en la cita, si no, ponemos uno base
        double precio = 200.0;
        if (cita.containsKey("precio")) {
            precio = Double.parseDouble(cita.get("precio").toString());
        }

        holder.txtInfo.setText("Barbero: " + barbero + " | Hora: " + hora);
        holder.txtDetalle.setText("Servicio: " + servicio + " - $" + precio);

        // CONFIGURACIÓN DE LOS BOTONES QUE DISEÑASTE
        double finalPrecio = precio;
        holder.btnFinalizar.setOnClickListener(v -> {
            listener.finalizar(idCita, barbero, finalPrecio);
        });

        holder.btnCancelar.setOnClickListener(v -> {
            listener.cancelar(idCita);
        });
    }

    @Override
    public int getItemCount() {
        return listaDeCitas.size();
    }

    class ViewHolderCita extends RecyclerView.ViewHolder {
        TextView txtInfo, txtDetalle;
        Button btnFinalizar, btnCancelar;

        ViewHolderCita(View vista) {
            super(vista);
            // Enlazamos los IDs de tu archivo item_cita_admin.xml
            txtInfo = vista.findViewById(R.id.txtInfoCita);
            txtDetalle = vista.findViewById(R.id.txtDetalleCita);
            btnFinalizar = vista.findViewById(R.id.btnFinalizar);
            btnCancelar = vista.findViewById(R.id.btnCancelar);
        }
    }
}