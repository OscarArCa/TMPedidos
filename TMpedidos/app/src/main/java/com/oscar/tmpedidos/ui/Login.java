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

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.oscar.tmpedidos.R;
import com.oscar.tmpedidos.databinding.FragmentLoginBinding;

public class Login extends Fragment {

    private FragmentLoginBinding binding;
    View view;
    private NavController navController;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentLoginBinding.inflate(inflater, container, false);
        return view = binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        navController = Navigation.findNavController(view);

        binding.btnInicioSesion.setOnClickListener(v -> btnInicioSesion());
    }

    private void btnInicioSesion() {
        String correoIngresado = binding.etUsuario.getText().toString().trim();
        String contraseniaIngresada = binding.etContrasenia.getText().toString().trim();

        if (correoIngresado.isEmpty() || contraseniaIngresada.isEmpty()) {
            Toast.makeText(requireContext(), "Completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("trabajadores")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    boolean encontrado = false;

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        String correo = document.getString("correo");
                        String contrasenia = document.getString("contraseña");

                        if (correoIngresado.equals(correo) && contraseniaIngresada.equals(contrasenia)) {
                            encontrado = true;

                            // 🔹 Guardar el trabajadorId en SharedPreferences
                            String trabajadorId = document.getId(); // id del documento en la colección "trabajadores"
                            SharedPreferences prefs = requireContext().getSharedPreferences("MisDatos", Context.MODE_PRIVATE);
                            prefs.edit().putString("trabajadorId", trabajadorId).apply();

                            Toast.makeText(requireContext(), "Bienvenido " + correoIngresado, Toast.LENGTH_LONG).show();

                            // Ir al fragmento Clientes
                            navController.navigate(R.id.clientes);
                            break;
                        }
                    }

                    if (!encontrado) {
                        Toast.makeText(requireContext(), "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(requireContext(), "Error de conexión: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
