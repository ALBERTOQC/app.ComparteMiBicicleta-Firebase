package es.albertqc.tarea5_albertoquismondo_sharemybike;

import android.graphics.BitmapFactory;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FileDownloadTask;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import es.albertqc.tarea5_albertoquismondo_sharemybike.databinding.FragmentItemBinding;
import es.albertqc.tarea5_albertoquismondo_sharemybike.pojos.Bike;


public class MyItemRecyclerViewAdapter extends RecyclerView.Adapter<MyItemRecyclerViewAdapter.ViewHolder> {

    private final List<Bike> mValues;


    private DatabaseReference mDatabase;
    private StorageReference mStorageReference;
    private String TAG="ShareMyBike";
    private boolean mLoaded=false;
    private MainPanelActivity mListener;

    public MyItemRecyclerViewAdapter(List<Bike> items, MainPanelActivity listener) {
        mListener=listener;
        mValues = items;
        loadBikesList();
    }


    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        return new ViewHolder(FragmentItemBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    //carga de productos de Firebase.
    private void loadBikesList() {
        if(mValues.isEmpty()) {
            mDatabase = FirebaseDatabase.getInstance().getReference();

            mDatabase.child("bikes_list").addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {

                    for (DataSnapshot productSnapshot : snapshot.getChildren()) {
                        Bike bike = productSnapshot.getValue(Bike.class);
                        downloadPhoto(bike);
                        mValues.add(bike);
                    }
                    notifyDataSetChanged(); //actualiza la lista después de añadir todos los elementos
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                }
            });
        }
    }
    //carga de fotos del Storage
    private void downloadPhoto(Bike c){

        mStorageReference= FirebaseStorage.getInstance().getReferenceFromUrl(c.getImage());
        try{
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            final File localFile=File.createTempFile("PNG_"+timeStamp,".png");
            mStorageReference.getFile(localFile).addOnSuccessListener(new OnSuccessListener<FileDownloadTask.TaskSnapshot>() {
                @Override
                public void onSuccess(FileDownloadTask.TaskSnapshot taskSnapshot) {
                    //Insert the downloaded image in its right position at the ArrayList

                    String url="gs://"+taskSnapshot.getStorage().getBucket()+"/"+taskSnapshot.getStorage().getName();;
                    Log.d(TAG,"Loaded "+url);
                    for(Bike c: mValues){
                        if(c.getImage().equals(url)){
                            c.setPhoto(BitmapFactory.decodeFile(localFile.getAbsolutePath()));
                            notifyDataSetChanged();
                            Log.d(TAG,"Loaded pic "+c.getImage()+";"+url+localFile.getAbsolutePath());
                        }
                    }
                }

            });
        }
        catch (IOException e){
            e.printStackTrace();
        }


    }

    public interface OnBikeBookingListener{
        public boolean onBikeBookingSelection(int pos);
    }




    @Override
    public void onBindViewHolder(final ViewHolder holder, int position) {
        holder.mItem = mValues.get(position);
        holder.mDire.setText(mValues.get(position).getOwner());
        holder.mDescrip.setText(mValues.get(position).getDescription());
        holder.mPhoto.setImageBitmap(mValues.get(position).getPhoto());
        //other fields
        holder.mCity.setText(mValues.get(position).getCity());
        holder.mLocali.setText(mValues.get(position).getLocation());
        holder.mBtnImg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mListener.onBikeBookingSelection(position))
                    holder.mBtnImg.setImageResource(android.R.drawable.ic_menu_agenda);
            }
        });
    }

    @Override
    public int getItemCount() {
        return mValues.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        public Bike mItem;

        public final TextView mDescrip;
        public final TextView mDire;
        public final ImageView mPhoto;
        public final TextView mCity;
        public final TextView mLocali;
        public final ImageButton mBtnImg;


        public ViewHolder(FragmentItemBinding binding) {
            super(binding.getRoot());

            mDescrip = binding.txtDescrip;
            mDire= binding.txtDire;
            mLocali= binding.txtLocali;
            mCity= binding.txtCity;
            mPhoto= binding.imgPhoto;
            mBtnImg= binding.btnMail;


        }


        @Override
        public String toString() {
            return super.toString() + " '" + mDire.getText() + "'";
        }

    }
}