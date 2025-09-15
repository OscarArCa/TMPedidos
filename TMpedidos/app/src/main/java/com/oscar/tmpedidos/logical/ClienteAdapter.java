package com.oscar.tmpedidos.logical;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.oscar.tmpedidos.R;
import com.oscar.tmpedidos.models.modelClientes;

import java.util.List;

public class ClienteAdapter extends RecyclerView.Adapter<ClienteAdapter.ClienteViewHolder> {

    private List<modelClientes> clienteList;
    private OnClienteClickListener listener;

    // Interfaz para manejar clics
    public interface OnClienteClickListener {
        void onClienteClick(modelClientes cliente);
    }

    // Constructor con listener
    public ClienteAdapter(List<modelClientes> clienteList, OnClienteClickListener listener) {
        this.clienteList = clienteList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ClienteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cliente, parent, false);
        return new ClienteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ClienteViewHolder holder, int position) {
        modelClientes cliente = clienteList.get(position);

        holder.tvNombreCliente.setText(cliente.getNombre());
        holder.tvDniRuc.setText(cliente.getDni());
        holder.tvDireccionCliente.setText(cliente.getDireccion());
        holder.imageView.setImageResource(R.drawable.ic_cliente);

        // Click listener
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onClienteClick(cliente);
            }
        });
    }

    @Override
    public int getItemCount() {
        return clienteList.size();
    }

    public static class ClienteViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombreCliente, tvDniRuc, tvDireccionCliente;
        ImageView imageView;

        public ClienteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombreCliente = itemView.findViewById(R.id.tvNombreCliente);
            tvDniRuc = itemView.findViewById(R.id.tvDniRuc);
            tvDireccionCliente = itemView.findViewById(R.id.tvDireccionCliente);
            imageView = itemView.findViewById(R.id.imageView2);
        }
    }
}