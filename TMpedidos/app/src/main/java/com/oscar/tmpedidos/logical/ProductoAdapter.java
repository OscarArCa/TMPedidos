package com.oscar.tmpedidos.logical;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.oscar.tmpedidos.R;
import com.oscar.tmpedidos.models.modelProductos;

import java.util.List;

public class ProductoAdapter extends RecyclerView.Adapter<ProductoAdapter.ProductoViewHolder> {

    private List<modelProductos> productosList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(modelProductos producto);
    }

    public ProductoAdapter(List<modelProductos> productosList, OnItemClickListener listener) {
        this.productosList = productosList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProductoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_producto, parent, false);
        return new ProductoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductoViewHolder holder, int position) {
        modelProductos producto = productosList.get(position);

        holder.tvNombre.setText(producto.getNombre());
        holder.tvDescripcion.setText(producto.getDescripcion());
        holder.tvPrecio.setText("S/. " + producto.getPrecio());

        Glide.with(holder.itemView.getContext())
                .load(producto.getFoto())
                .placeholder(R.drawable.ic_categories)
                .into(holder.imgProducto);

        holder.itemView.setOnClickListener(v -> listener.onItemClick(producto));
    }

    @Override
    public int getItemCount() {
        return productosList.size();
    }

    static class ProductoViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProducto;
        TextView tvNombre, tvDescripcion, tvPrecio;

        public ProductoViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProducto = itemView.findViewById(R.id.imgProducto);
            tvNombre = itemView.findViewById(R.id.tvNombreProductos);
            tvDescripcion = itemView.findViewById(R.id.tvDescripcionProductos);
            tvPrecio = itemView.findViewById(R.id.tvPrecioProductos);
        }
    }
}
