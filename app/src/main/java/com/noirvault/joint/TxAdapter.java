package com.noirvault.joint;

import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class TxAdapter extends RecyclerView.Adapter<TxAdapter.VH> {
    private final List<String> items;

    public TxAdapter(List<String> items) {
        this.items = items;
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tv;
        VH(View v) {
            super(v);
            tv = (TextView) v;
        }
    }

    @Override
    public VH onCreateViewHolder(ViewGroup parent, int viewType) {
        TextView tv = new TextView(parent.getContext());
        tv.setPadding(12, 24, 12, 24);
        tv.setTextSize(14f);
        return new VH(tv);
    }

    @Override
    public void onBindViewHolder(VH holder, int position) {
        String line = items.get(position);
        holder.tv.setText(line);
        boolean isOutgoing = line.contains("-KES");
        holder.tv.setTextColor(Color.parseColor(isOutgoing ? "#F87171" : "#34D399"));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }
}
