package com.oscar.tmpedidos.ui;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.oscar.tmpedidos.R;
import com.oscar.tmpedidos.databinding.FragmentDetalleProductoBinding;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DetalleProducto extends Fragment {

    private FragmentDetalleProductoBinding binding;
    private String productoId;
    private double precioProducto;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            productoId = getArguments().getString("productoId");
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentDetalleProductoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (productoId != null && !productoId.isEmpty()) {
            cargarProducto(productoId);
        } else {
            Toast.makeText(getContext(), "No se recibió el producto", Toast.LENGTH_SHORT).show();
        }

        binding.btnAgregar.setOnClickListener(v -> agregarAlCarrito());
    }

    private void cargarProducto(String idProducto) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("productos").document(idProducto)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String nombre = documentSnapshot.contains("nombre") ? documentSnapshot.getString("nombre") : "Sin nombre";
                        precioProducto = documentSnapshot.contains("precio") ? documentSnapshot.getDouble("precio") : 0.0;
                        String descripcion = documentSnapshot.contains("descripcion") ? documentSnapshot.getString("descripcion") : "Sin descripción";
                        String fotoUrl = documentSnapshot.contains("foto") ? documentSnapshot.getString("foto") : null;
                        long stock = documentSnapshot.contains("stock") ? documentSnapshot.getLong("stock") : 1;

                        binding.tvNombreProducto.setText(nombre);
                        binding.tvPrecioProductos.setText("S/." + String.format("%.2f", precioProducto));
                        binding.tvPresioTotal.setText("S/." + String.format("%.2f", precioProducto));
                        binding.tvDescripcionProductos.setText(descripcion);

                        if (fotoUrl != null && !fotoUrl.isEmpty()) {
                            Glide.with(this)
                                    .load(fotoUrl)
                                    .placeholder(R.drawable.ic_categories)
                                    .into(binding.imgProducto);
                        } else {
                            binding.imgProducto.setImageResource(R.drawable.ic_categories);
                        }

                        // Spinner de cantidad
                        int stockInt = (int) stock;
                        String[] cantidades = new String[stockInt];
                        for (int i = 0; i < stockInt; i++) cantidades[i] = String.valueOf(i + 1);

                        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(),
                                android.R.layout.simple_spinner_item, cantidades);
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        binding.spCantidad.setAdapter(adapter);

                        binding.spCantidad.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                            @Override
                            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                                int cantidad = Integer.parseInt(parent.getItemAtPosition(position).toString());
                                double total = precioProducto * cantidad;
                                binding.tvPresioTotal.setText("S/." + String.format("%.2f", total));
                            }

                            @Override
                            public void onNothingSelected(AdapterView<?> parent) {
                                binding.tvPresioTotal.setText("S/." + String.format("%.2f", precioProducto));
                            }
                        });

                    } else {
                        Toast.makeText(getContext(), "El producto no existe", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(), "Error al cargar producto", Toast.LENGTH_SHORT).show()
                );
    }

    private void agregarAlCarrito() {
        Context context = getContext();
        if (context == null) return;

        String clienteId = context.getSharedPreferences("MisDatos", Context.MODE_PRIVATE)
                .getString("clienteIdSeleccionado", null);

        if (clienteId == null) {
            Toast.makeText(context, "Seleccione un cliente primero", Toast.LENGTH_SHORT).show();
            return;
        }

        int cantidad = Integer.parseInt(binding.spCantidad.getSelectedItem().toString());
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("carritos").whereEqualTo("id_cliente", clienteId)
                .get()
                .addOnSuccessListener(query -> {
                    if (!query.isEmpty()) {
                        // Actualizar carrito existente
                        DocumentSnapshot doc = query.getDocuments().get(0);
                        List<Map<String, Object>> productos = (List<Map<String, Object>>) doc.get("productos");
                        if (productos == null) productos = new ArrayList<>();

                        boolean existe = false;
                        for (Map<String, Object> p : productos) {
                            if (productoId.equals(p.get("id_producto"))) {
                                int prevCantidad = ((Long) p.get("cantidad")).intValue();
                                p.put("cantidad", prevCantidad + cantidad);
                                existe = true;
                                break;
                            }
                        }

                        if (!existe) {
                            Map<String, Object> nuevoProducto = new HashMap<>();
                            nuevoProducto.put("id_producto", productoId);
                            nuevoProducto.put("cantidad", cantidad);
                            productos.add(nuevoProducto);
                        }

                        doc.getReference().update("productos", productos)
                                .addOnSuccessListener(aVoid ->
                                        Toast.makeText(context, "Producto agregado al carrito", Toast.LENGTH_SHORT).show()
                                )
                                .addOnFailureListener(e ->
                                        Toast.makeText(context, "Error al actualizar carrito", Toast.LENGTH_SHORT).show()
                                );

                    } else {
                        // Crear carrito nuevo
                        Map<String, Object> data = new HashMap<>();
                        data.put("id_cliente", clienteId);

                        List<Map<String, Object>> productos = new ArrayList<>();
                        Map<String, Object> nuevoProducto = new HashMap<>();
                        nuevoProducto.put("id_producto", productoId);
                        nuevoProducto.put("cantidad", cantidad);
                        productos.add(nuevoProducto);

                        data.put("productos", productos);

                        db.collection("carritos").add(data)
                                .addOnSuccessListener(aVoid ->
                                        Toast.makeText(context, "Carrito creado y producto agregado", Toast.LENGTH_SHORT).show()
                                )
                                .addOnFailureListener(e ->
                                        Toast.makeText(context, "Error al crear carrito", Toast.LENGTH_SHORT).show()
                                );
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(context, "Error al obtener carrito", Toast.LENGTH_SHORT).show()
                );
    }
}
