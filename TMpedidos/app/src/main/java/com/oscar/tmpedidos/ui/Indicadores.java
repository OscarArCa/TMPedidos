package com.oscar.tmpedidos.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.oscar.tmpedidos.databinding.FragmentIndicadoresBinding;

public class Indicadores extends Fragment {

    private FragmentIndicadoresBinding binding;
    private View view;
    private Context context;
    private NavController navController;
    private FirebaseFirestore db;

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentIndicadoresBinding.inflate(inflater, container, false);
        return view = binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        context = getContext();
        navController = Navigation.findNavController(view);
        db = FirebaseFirestore.getInstance();

        cargarIndicadores();
    }

    private void cargarIndicadores() {
        // 🔹 Recuperar trabajadorId de SharedPreferences
        SharedPreferences prefs = requireContext().getSharedPreferences("MisDatos", Context.MODE_PRIVATE);
        String trabajadorId = prefs.getString("trabajadorId", null);

        if (trabajadorId == null) {
            Toast.makeText(context, "No se encontró trabajador logeado", Toast.LENGTH_SHORT).show();
            return;
        }

        // 🔹 Consultar Firestore por trabajadorId
        db.collection("indicadores")
                .whereEqualTo("trabajadorId", trabajadorId)
                .limit(1) // asumimos un doc por trabajador
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (!querySnapshot.isEmpty()) {
                        DocumentSnapshot doc = querySnapshot.getDocuments().get(0);

                        Long exitosos = doc.getLong("exitosos");
                        Long noExitosos = doc.getLong("noExitosos");
                        Long numPedidos = doc.getLong("numPedidos");
                        Long numPedidosPendientes = doc.getLong("numPedidosPendientes");
                        Long puntosVisita = doc.getLong("puntosVisita");
                        Double montoVentas = doc.getDouble("montoVentas");

                        // 🔹 Setear valores en los TextView
                        binding.tvPtVstTotales.setText("Puntos de visita totales: " + puntosVisita);
                        binding.tvPtVisitados.setText("Puntos visitados: " + exitosos);
                        binding.tvPtNoVisitados.setText("Puntos no visitados: " + noExitosos);
                        binding.tvVisitasExitosas.setText("Visitas exitosas: " + exitosos);
                        binding.tvVisitasNoExitosas.setText("Visitas no exitosas: " + noExitosos);

                        binding.tvVisitados.setText(calcularPorcentaje(exitosos, puntosVisita) + "% Visitados");
                        binding.tvPedido.setText(numPedidos + " pedidos realizados");
                        binding.tvNoPedido.setText((puntosVisita - numPedidos) + " no realizaron pedido");
                        binding.tvPendiente.setText(numPedidosPendientes + " pedidos pendientes");
                        binding.tvTotalVentas.setText("Monto total ventas: S/. " + montoVentas);
                    } else {
                        Toast.makeText(context, "No se encontraron indicadores", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(context, "Error al cargar indicadores: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    private int calcularPorcentaje(Long parte, Long total) {
        if (parte == null || total == null || total == 0) return 0;
        return (int) ((parte * 100) / total);
    }
}
