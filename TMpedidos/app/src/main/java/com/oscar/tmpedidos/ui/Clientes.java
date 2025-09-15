package com.oscar.tmpedidos.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.oscar.tmpedidos.R;
import com.oscar.tmpedidos.logical.ClienteAdapter;
import com.oscar.tmpedidos.databinding.FragmentClientesBinding;
import com.oscar.tmpedidos.models.modelClientes;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Clientes extends Fragment {

    FragmentClientesBinding binding;
    View view;
    Context context;
    NavController navController;
    ClienteAdapter clienteAdapter;
    List<modelClientes> clienteList;
    FirebaseFirestore db;
    String trabajadorIdLogeado;

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentClientesBinding.inflate(inflater, container, false);
        return view = binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        context = getContext();
        navController = Navigation.findNavController(view);
        db = FirebaseFirestore.getInstance();

        binding.btnCerrarSesion.setOnClickListener(v -> btnCerrarSesion());
        binding.btnIndicadores.setOnClickListener(v -> btnIndicadores());

        SharedPreferences prefs = context.getSharedPreferences("MisDatos", Context.MODE_PRIVATE);
        trabajadorIdLogeado = prefs.getString("trabajadorId", null);

        if (trabajadorIdLogeado == null) {
            Toast.makeText(context, "Error: no se encontró trabajadorId", Toast.LENGTH_LONG).show();
            return;
        }

        clienteList = new ArrayList<>();
        clienteAdapter = new ClienteAdapter(clienteList, cliente -> mostrarPopupCliente(cliente));

        binding.rvClientes.setLayoutManager(new LinearLayoutManager(context));
        binding.rvClientes.setAdapter(clienteAdapter);

        cargarClientesTrabajador();
    }

    private void btnCerrarSesion() {
        navController.navigate(R.id.login);
    }

    private void btnIndicadores() {
        navController.navigate(R.id.indicadores);
    }

    private void cargarClientesTrabajador() {
        db.collection("vinculaciones")
                .whereEqualTo("trabajadorId", trabajadorIdLogeado)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                            String clienteId = doc.getString("clienteId");

                            if (clienteId != null) {
                                db.collection("clientes").document(clienteId)
                                        .get()
                                        .addOnSuccessListener(clienteDoc -> {
                                            if (clienteDoc.exists()) {
                                                String nombre = clienteDoc.getString("nombre");
                                                String dni = clienteDoc.getString("dni");
                                                String direccion = clienteDoc.getString("direccion");

                                                modelClientes cliente = new modelClientes(nombre, dni, direccion);
                                                cliente.setId(clienteDoc.getId());

                                                clienteList.add(cliente);
                                                clienteAdapter.notifyDataSetChanged();
                                            }
                                        });
                            }
                        }
                    } else {
                        Toast.makeText(context, "No hay clientes asignados", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(context, "Error cargando vinculaciones: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    private void mostrarPopupCliente(modelClientes cliente) {
        View popupView = LayoutInflater.from(context).inflate(R.layout.fragment_popup_cliente, null);
        android.app.Dialog dialog = new android.app.Dialog(requireContext());
        dialog.setContentView(popupView);

        if (dialog.getWindow() != null)
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        Button btnRealizarPedido = popupView.findViewById(R.id.btnRealizarPedido);
        Button btnNoRealizarPedido = popupView.findViewById(R.id.btnNoRealizarPedido);
        Button btnCancelar = popupView.findViewById(R.id.btnCancelar);

        btnRealizarPedido.setOnClickListener(v -> {
            setClienteSeleccionado(cliente);  // Guardamos cliente seleccionado
            navController.navigate(R.id.categorias);
            dialog.dismiss();
        });

        btnNoRealizarPedido.setOnClickListener(v -> {
            dialog.dismiss();
            mostrarPopupMotivo(cliente);
        });

        btnCancelar.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    /** Guarda cliente seleccionado temporalmente */
    private void setClienteSeleccionado(modelClientes cliente) {
        SharedPreferences prefs = context.getSharedPreferences("MisDatos", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("clienteIdSeleccionado", cliente.getId());
        editor.putString("clienteNombreSeleccionado", cliente.getNombre()); // opcional
        editor.apply();
    }

    /** Obtiene cliente seleccionado */
    public static String getClienteSeleccionado(Context context) {
        return context.getSharedPreferences("MisDatos", Context.MODE_PRIVATE)
                .getString("clienteIdSeleccionado", null);
    }


    private void mostrarPopupMotivo(modelClientes cliente) {
        View popupView = LayoutInflater.from(context).inflate(R.layout.fragment_popup_cliente2, null);

        android.app.Dialog dialog = new android.app.Dialog(requireContext());
        dialog.setContentView(popupView);

        if (dialog.getWindow() != null)
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        Button btnOpcion1 = popupView.findViewById(R.id.btnOpcion1);
        Button btnOpcion2 = popupView.findViewById(R.id.btnOpcion2);
        Button btnOpcion3 = popupView.findViewById(R.id.btnOpcion3);
        Button btnCancelar = popupView.findViewById(R.id.btnCancelarAccion);

        btnOpcion1.setOnClickListener(v -> { guardarIndicadorNoExitoso(cliente, btnOpcion1.getText().toString()); dialog.dismiss(); });
        btnOpcion2.setOnClickListener(v -> { guardarIndicadorNoExitoso(cliente, btnOpcion2.getText().toString()); dialog.dismiss(); });
        btnOpcion3.setOnClickListener(v -> { guardarIndicadorNoExitoso(cliente, btnOpcion3.getText().toString()); dialog.dismiss(); });
        btnCancelar.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    // === MÉTODO PARA GUARDAR VISITA NO EXITOSA ===
    private void guardarIndicadorNoExitoso(modelClientes cliente, String motivo) {
        String fechaHoy = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        db.collection("indicadores")
                .whereEqualTo("trabajadorId", trabajadorIdLogeado)
                .whereEqualTo("fecha", fechaHoy)
                .get()
                .addOnSuccessListener(query -> {
                    Map<String, Object> nuevaVisita = new HashMap<>();
                    nuevaVisita.put("clienteId", cliente.getId());
                    nuevaVisita.put("exitoso", "0");
                    nuevaVisita.put("motivo", motivo);

                    if (!query.isEmpty()) {
                        DocumentSnapshot doc = query.getDocuments().get(0);
                        List<Map<String, Object>> visitas = (List<Map<String, Object>>) doc.get("visitas");
                        if (visitas == null) visitas = new ArrayList<>();

                        boolean clienteYaExiste = false;

                        for (int i = 0; i < visitas.size(); i++) {
                            Map<String, Object> v = visitas.get(i);
                            if (cliente.getId().equals(v.get("clienteId"))) {
                                visitas.set(i, nuevaVisita);
                                clienteYaExiste = true;
                                break;
                            }
                        }

                        if (!clienteYaExiste) {
                            visitas.add(nuevaVisita);
                            doc.getReference().update("noExitosos", FieldValue.increment(1));
                        }

                        doc.getReference().update("visitas", visitas);
                    } else {
                        // Crear registro nuevo del día
                        Map<String, Object> data = new HashMap<>();
                        data.put("fecha", fechaHoy);
                        data.put("trabajadorId", trabajadorIdLogeado);
                        data.put("exitosos", 0);
                        data.put("noExitosos", 1);
                        data.put("montoVentas", 0.0);
                        data.put("numPedidos", 0);
                        data.put("numPedidosPendientes", 0);
                        data.put("puntosVisita", 0);

                        List<Map<String, Object>> visitas = new ArrayList<>();
                        visitas.add(nuevaVisita);
                        data.put("visitas", visitas);

                        db.collection("indicadores").add(data);
                    }
                });
    }
}
