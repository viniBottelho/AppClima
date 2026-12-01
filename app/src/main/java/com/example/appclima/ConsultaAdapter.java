package com.example.appclima;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class ConsultaAdapter extends RecyclerView.Adapter<ConsultaAdapter.ViewHolder> {

    private List<Consulta> consultas;

    public interface OnItemClickListener {
        void onItemClick(Consulta consulta);
    }

    public interface OnItemLongClickListener {
        void onItemLongClick(Consulta consulta);
    }

    private OnItemClickListener listener;
    private OnItemLongClickListener longListener;

    public ConsultaAdapter(List<Consulta> consultas) {
        this.consultas = consultas;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setOnItemLongClickListener(OnItemLongClickListener listener) {
        this.longListener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_2, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Consulta consulta = consultas.get(position);

        holder.txt1.setText(
                (consulta.isFavorita() ? "★ " : "") + consulta.getDataHora()
        );

        holder.txt2.setText(
                consulta.getTemperatura() + " °C | " + consulta.getCondicao()
                        + String.format(Locale.getDefault(),
                        "\nLat: %.5f | Long: %.5f",
                        consulta.getLatitude(), consulta.getLongitude())
                        + "\nObservação: " + consulta.getObservacao()
        );

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(consulta);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (longListener != null) {
                longListener.onItemLongClick(consulta);
            }

            return true;
        });
    }

    @Override
    public int getItemCount() {
        return consultas.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        TextView txt1;
        TextView txt2;

        public ViewHolder(View itemView) {
            super(itemView);

            txt1 = itemView.findViewById(android.R.id.text1);
            txt2 = itemView.findViewById(android.R.id.text2);
        }
    }
}
