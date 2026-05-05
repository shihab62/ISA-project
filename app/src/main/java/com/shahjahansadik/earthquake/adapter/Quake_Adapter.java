package com.shahjahansadik.earthquake.adapter;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.shahjahansadik.earthquake.R;
import com.shahjahansadik.earthquake.activity.Map_Activity;
import com.shahjahansadik.earthquake.model.Earth_quake_model_class;

import java.util.List;

public class Quake_Adapter extends RecyclerView.Adapter<Quake_Adapter.View_Holder> {


    Context context;

    List<Earth_quake_model_class> earth_quake_model_classList;

    GradientDrawable gd;


    public Quake_Adapter(Context context, List<Earth_quake_model_class> earth_quake_model_classLists){
        this.context = context;
        this.earth_quake_model_classList = earth_quake_model_classLists;

    }

    public class View_Holder extends RecyclerView.ViewHolder{

        TextView txtMag,txtPlace,txtTime;
        LinearLayout clck_button_lay;
        public View_Holder(@NonNull View itemView) {
            super(itemView);

            txtMag = itemView.findViewById(R.id.txtMag);
            txtPlace = itemView.findViewById(R.id.txtPlace);
            txtTime = itemView.findViewById(R.id.txtTime);
            clck_button_lay = itemView.findViewById(R.id.clck_button_lay);
        }
    }//>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>


    @NonNull
    @Override
    public View_Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(context);
        View My_view = layoutInflater.inflate(R.layout.item_quake_xml,parent,false);


        return new View_Holder(My_view);
    }

    @Override
    public void onBindViewHolder(@NonNull View_Holder holder, int position) {


        Earth_quake_model_class hasmap = earth_quake_model_classList.get(position);

        String id = hasmap.getId();
        double magnitude = hasmap.getMagnitude();
        String place = hasmap.getPlace();
        String time = hasmap.getTime();
        double do_longitude = hasmap.getLongitude();
        double do_latitude = hasmap.getLatitude();
        double do_depth = hasmap.getDepth();





            holder.txtMag.setText("" + magnitude);
            holder.txtPlace.setText(place);
            holder.txtTime.setText(time);


            if (magnitude >= 6.0) {
                color("#c81e11");
                holder.txtMag.setBackground(gd);
            } else if (magnitude >= 5.0) {
                color("#ec2516");
                holder.txtMag.setBackground(gd);
            } else if (magnitude >= 4.0) {
                color("#ff701f");
                holder.txtMag.setBackground(gd);
            } else if (magnitude >= 3.0) {
                color("#fdca2c");
                holder.txtMag.setBackground(gd);
            } else if (magnitude >= 2.0) {
                color("#f7f835");
                holder.txtMag.setBackground(gd);
            } else {
                color("#95f879");
                holder.txtMag.setBackground(gd);
            }


            holder.clck_button_lay.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Map_Activity.ID = id;
                    Map_Activity.LAT = do_latitude;
                    Map_Activity.LNG = do_longitude;
                    Map_Activity.DEP = do_depth;
                    context.startActivity(new Intent(context, Map_Activity.class));
                }
            });



    }

    @Override
    public int getItemCount() {
        return earth_quake_model_classList.size();
    }




    private void color(String color){
        gd= new GradientDrawable();
        gd.setColor(Color.parseColor(color)); // Background color
        gd.setCornerRadius(24); // Radius in pixels

    }





}



