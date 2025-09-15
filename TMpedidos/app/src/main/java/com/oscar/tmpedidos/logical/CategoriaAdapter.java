package com.oscar.tmpedidos.logical;

import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.oscar.tmpedidos.R;
import com.oscar.tmpedidos.models.modelCategorias;

import java.util.List;

public class CategoriaAdapter extends RecyclerView.Adapter<CategoriaAdapter.CategoriaViewHolder> {

    private final List<modelCategorias> categorias;
    private final OnItemClickListener listener;

    // Interfaz para manejar el click en una categoría
    public interface OnItemClickListener {
        void onItemClick(modelCategorias categoria);
    }

    public CategoriaAdapter(List<modelCategorias> categorias, OnItemClickListener listener) {
        this.categorias = categorias;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CategoriaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_categoria, parent, false);
        return new CategoriaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoriaViewHolder holder, int position) {
        modelCategorias categoria = categorias.get(position);

        // Nombre
        holder.tvNombre.setText(categoria.getNombre());

        // Imagen con Glide
        Glide.with(holder.itemView.getContext())
                .load(categoria.getUrl()) // campo "url"
                .placeholder(R.drawable.ic_categories) // mientras carga
                .error(R.drawable.ic_categories)       // si falla
                .listener(new RequestListener<Drawable>() {
                    @Override
                    public boolean onLoadFailed(
                            GlideException e,
                            Object model,
                            Target<Drawable> target,
                            boolean isFirstResource
                    ) {
                        Toast.makeText(holder.itemView.getContext(),
                                "Error al cargar imagen de " + categoria.getNombre(),
                                Toast.LENGTH_SHORT).show();
                        return false; // Glide aún muestra el placeholder de error
                    }

                    @Override
                    public boolean onResourceReady(
                            Drawable resource,
                            Object model,
                            Target<Drawable> target,
                            DataSource dataSource,
                            boolean isFirstResource
                    ) {
                        return false;
                    }
                })
                .into(holder.imgCategoria);

        // Click en la card
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(categoria);
            }
        });
    }

    @Override
    public int getItemCount() {
        return categorias != null ? categorias.size() : 0;
    }

    // ViewHolder
    public static class CategoriaViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre;
        ImageView imgCategoria;

        public CategoriaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreCategoria);
            imgCategoria = itemView.findViewById(R.id.imgCategoria);
        }
    }
}
