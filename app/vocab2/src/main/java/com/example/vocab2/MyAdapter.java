package com.example.vocab2;

import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.RecyclerView;

import org.jspecify.annotations.NonNull;

import java.io.Serializable;
import java.util.ArrayList;

public class MyAdapter extends RecyclerView.Adapter<MyAdapter.ViewHolder> {


   private Context context;
   private ArrayList<Vocab> data;


   // Constructor để khởi tạo Adapter với dữ liệu và Context
   public MyAdapter(Context context, ArrayList<Vocab> data) {
       this.context = context;
       this.data = data;
   }


   // Tạo ViewHolder cho mỗi mục trong danh sách
   @NonNull
   @Override
   public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
       View view = LayoutInflater.from(context).inflate(R.layout.item_list, parent, false);
       return new ViewHolder(view);
   }


   @Override
   public void onBindViewHolder(@NonNull MyAdapter.ViewHolder holder, int position) {
       String item = data.get(position).term;
       holder.textView.setText(item);
   }


   // Trả về số lượng mục trong danh sách
   @Override
   public int getItemCount() {
       return data.size();
   }


   public class ViewHolder extends RecyclerView.ViewHolder {
       TextView textView;


       public ViewHolder(@NonNull View itemView) {
           super(itemView);
           textView = itemView.findViewById(R.id.text_view);
           textView.setOnClickListener(v -> {
               int position = getAdapterPosition();
//               Intent intent = new Intent(context, VocabDetailActivity.class);
//               intent.putExtra("vocab", data.get(position));
//               context.startActivity(intent);
               if (context.getResources().getConfiguration().orientation == Configuration.ORIENTATION_PORTRAIT) {

                   Intent intent = new Intent(context, VocabDetailActivity.class);
                   intent.putExtra("vocab", data.get(position));
                   context.startActivity(intent);

               } else {

                   VocabFragment vocabFragment = new VocabFragment(data.get(position));

                   FragmentManager fragmentManager = ((MainActivity) context).getSupportFragmentManager();

                   FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();

                   fragmentTransaction.replace(R.id.fragment_container, vocabFragment);

                   fragmentTransaction.commitAllowingStateLoss();

               }
           });
       }


   }
}
class Vocab implements Serializable {
   String term;
   String def;
   String ipa;


   public Vocab(String term, String def, String ipa) {
       this.term = term;
       this.def = def;
       this.ipa = ipa;
   }
}

