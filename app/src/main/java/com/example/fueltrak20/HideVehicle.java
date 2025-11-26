package com.example.fueltrak20;

import android.app.ListActivity;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;

import com.example.fueltrak19.R;

public class HideVehicle extends ListActivity{
	 // constants used with visual elements (TextView for fields we hide to keep display simpler)
	protected static final int INVISIBLE = 4;
    protected static final int VISIBLE = 0;
	protected static final int GONE = 8;
	protected TextView errorMsg;
	protected LinearLayout hideview;
	protected LinearLayout deleteview;
//	Long DeleteVehicleId;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.vehhide);
    	errorMsg = (TextView) findViewById(R.id.error);
		hideview= (LinearLayout) findViewById(R.id.hideview);
		deleteview=(LinearLayout) findViewById(R.id.deleteview);
		hideview.setVisibility(View.VISIBLE);
		deleteview.setVisibility(View.GONE);
	    showvehiclelist();
	        
// setup handler for EXIT button
        Button btnOk = (Button) findViewById(R.id.btnOk);
        btnOk.setOnClickListener(new View.OnClickListener() {
           public void onClick(View arg0) {
        	   int i=Home.vehicle.getId();
        	   if(Home.vehicle.getInt("enabled")>0){
        		   Home.vehicle.movenext();
         	   }
	           finish();
           }
        });
// setup handler for CANCEL button
        Button btnConfirm = (Button) findViewById(R.id.CancelButton);
        btnConfirm.setOnClickListener(new View.OnClickListener() {
           public void onClick(View arg0) {
   				deleteview.setVisibility(GONE);
   				hideview.setVisibility(VISIBLE);
           }
        });
// setup handler for DELETE button
        Button btnDelete = (Button) findViewById(R.id.DeleteButton);
        btnDelete.setOnClickListener(new View.OnClickListener() {
           public void onClick(View arg0) {
        	   Home.vehicle.delete();
        	   deleteview.setVisibility(GONE);
        	   hideview.setVisibility(VISIBLE);
           }
        });
// setup handler for LONG click on listview
    ListView lv=getListView();
    lv.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
    	@Override
    	public boolean onItemLongClick(AdapterView<?> av,View v, int pos, long id){
//    		DeleteVehicleId=id;
    		deleteVehicle(pos,id);
    		return true;
    	}    	
    });
    }
@Override
// PICK VEHICLE FROM LIST
	protected void onListItemClick(ListView l, View v, int position, long id) {
		super.onListItemClick(l, v, position, id);
		if(!Home.vehicle.hide(id)){
			errorMsg.setVisibility(VISIBLE);
//		};
//		if(Home.vehicle.countShown()==0){
//			errorMsg.setVisibility(VISIBLE);
//			Home.vehicle.hide(id);  //toggle back
		}else{errorMsg.setVisibility(GONE);}
//		showvehiclelist();
	}
    private void showvehiclelist() {
    	int currentVehicle=Home.vehicle.getId(); // list will corrupt vehicle - listcursor?
     	String [] COLS = { "name", "year", "make", "model", "enabled", "units"};
     	int[] TO = { R.id.col1, R.id.col2, R.id.col3, R.id.col4, R.id.col5 , R.id.col6,0};
     	SimpleCursorAdapter adapter = new SimpleCursorAdapter(this,R.layout.vehitem,Home.vehicle.listcursor,COLS,TO);
     	adapter.setViewBinder(new ChgSimple());
     	setListAdapter(adapter);
     	Home.vehicle.moveto(currentVehicle); //restore vehicle
     }
    class ChgSimple implements SimpleCursorAdapter.ViewBinder {
        public boolean setViewValue(View view, Cursor lcursor, int columnIndex) {
          boolean retval = false;
            if (!(view instanceof TextView)) return false;  //from chatgpt
          TextView tv = (TextView) view;
          if(lcursor.getInt(10)==1){tv.setTextColor(Color.YELLOW);}
          	else{tv.setTextColor(Color.WHITE);}
      	return retval; 
        }
     }
	private void deleteVehicle(int pos,long id){
		int shown1=Home.vehicle.countShown();
		Home.vehicle.hide(id);
		if(Home.vehicle.countShown()==0 || shown1==0){
			Home.vehicle.hide(id);
			errorMsg.setVisibility(VISIBLE);}  
		else{
			Home.vehicle.hide(id);
			errorMsg.setVisibility(GONE);
			hideview.setVisibility(GONE);
			deleteview.setVisibility(VISIBLE);
			Home.vehicle.listcursor().moveToPosition(pos);
		    TextView Wording=(TextView)findViewById(R.id.wording);
		    String words="Confirm that you want to delete this vehicle\n"+
		    	Home.vehicle.listcursor().getString(1)+"\n"+
		    	Home.vehicle.listcursor().getString(2)+" "+
		    	Home.vehicle.listcursor().getString(3)+" "+
		    	Home.vehicle.listcursor().getString(4);
		    Wording.setText(words);
		}
	}
}
