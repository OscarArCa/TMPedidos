package com.oscar.tmpedidos.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.oscar.tmpedidos.R;
import com.oscar.tmpedidos.logical.CategoriaAdapter;
import com.oscar.tmpedidos.databinding.FragmentCategoriasBinding;
import com.oscar.tmpedidos.models.modelCategorias;

import java.util.ArrayList;
import java.util.List;

public class Categorias extends Fragment {

    private FragmentCategoriasBinding binding;
    private NavController navController;
    private FirebaseFirestore db;
    private CategoriaAdapter categoriaAdapter;
    private List<modelCategorias> categoriaList;

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentCategoriasBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        navController = Navigation.findNavController(view);

        db = FirebaseFirestore.getInstance();
        categoriaList = new ArrayList<>();

        // Configurar RecyclerView en formato grid (2 columnas)
        binding.rvCategorias.setLayoutManager(new GridLayoutManager(getContext(), 2));

        // Adapter con listener de click
        categoriaAdapter = new CategoriaAdapter(categoriaList, categoria -> {
            // Pasar el id de la categoría a Productos
            Bundle bundle = new Bundle();
            bundle.putString("categoriaId", categoria.getId());
            navController.navigate(R.id.productos, bundle);
        });

        binding.rvCategorias.setAdapter(categoriaAdapter);

        cargarCategorias();
    }

    private void cargarCategorias() {
        db.collection("categorias")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    categoriaList.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        modelCategorias categoria = doc.toObject(modelCategorias.class);
                        categoria.setId(doc.getId()); // asignar el id del documento
                        categoriaList.add(categoria);
                    }
                    categoriaAdapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    // aquí podrías poner un Toast si quieres mostrar el error
                });
    }
}
