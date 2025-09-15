package com.oscar.tmpedidos.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.oscar.tmpedidos.R;
import com.oscar.tmpedidos.databinding.FragmentClientesBinding;
import com.oscar.tmpedidos.databinding.FragmentHistorialPagosBinding;
import com.oscar.tmpedidos.logical.ClienteAdapter;
import com.oscar.tmpedidos.models.modelClientes;

import java.util.ArrayList;
import java.util.List;

public class Historial_Pagos extends Fragment {

    FragmentHistorialPagosBinding binding;
    View view;
    Context context;
    NavController navController;
    FirebaseFirestore db;

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentHistorialPagosBinding.inflate(inflater, container, false);
        return view = binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        context = getContext();
        navController = Navigation.findNavController(view);
        db = FirebaseFirestore.getInstance();
    }

}