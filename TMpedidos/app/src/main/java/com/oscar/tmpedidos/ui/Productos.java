package com.oscar.tmpedidos.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.oscar.tmpedidos.R;
import com.oscar.tmpedidos.databinding.FragmentProductosBinding;
import com.oscar.tmpedidos.logical.ProductoAdapter;
import com.oscar.tmpedidos.models.modelProductos;

import java.util.ArrayList;
import java.util.List;

public class Productos extends Fragment {

    private FragmentProductosBinding binding;
    private NavController navController;

    private ProductoAdapter productoAdapter;
    private List<modelProductos> productosList;
    private String idCategoria;

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentProductosBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        navController = Navigation.findNavController(view);

        if (getArguments() != null) {
            idCategoria = getArguments().getString("categoriaId", null);
        }

        productosList = new ArrayList<>();
        binding.rvProductos.setLayoutManager(new GridLayoutManager(getContext(), 2));

        // Adapter con listener que envía el objeto completo
        productoAdapter = new ProductoAdapter(productosList, producto -> {
            if (producto.getId() != null) {
                Bundle bundle = new Bundle();
                bundle.putString("productoId", producto.getId());
                navController.navigate(R.id.detalleProducto, bundle);
            } else {
                Toast.makeText(getContext(), "No se pudo obtener el ID del producto", Toast.LENGTH_SHORT).show();
            }
        });

        binding.rvProductos.setAdapter(productoAdapter);

        if (idCategoria != null) {
            cargarProductosPorCategoria(idCategoria);
        } else {
            Toast.makeText(getContext(), "No se recibió categoría", Toast.LENGTH_SHORT).show();
        }
    }

    private void cargarProductosPorCategoria(String idCategoria) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("productos")
                .whereEqualTo("categorias", idCategoria)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    productosList.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        modelProductos producto = doc.toObject(modelProductos.class);
                        producto.setId(doc.getId());
                        productosList.add(producto);
                    }
                    productoAdapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(), "Error al cargar productos", Toast.LENGTH_SHORT).show()
                );
    }
}
