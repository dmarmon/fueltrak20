package com.example.fueltrak20;

import com.example.fueltrak19.R;

import android.app.AlertDialog;
import android.app.ListActivity;
import android.content.DialogInterface;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.*;
//import android.view.View.OnClickListener;
import android.widget.*;

public class History extends ListActivity {
@Override
   public void onCreate(Bundle savedInstancesState) {
      super.onCreate(savedInstancesState);
      setContentView(R.layout.history);
      showhistory();
      
   }
   private void showhistory() {
	  FuelTrakDB refueldb = new FuelTrakDB(this);  //connect to db
      SQLiteDatabase db = refueldb.getReadableDatabase();
      Cursor histcursor=db.rawQuery("select r._id, strftime('%m/%d',r.time/1000,'unixepoch') as datestr, location_description as town_name,v._id as vehicle_id,round(r.gallons,1) as gals,r.miles as miles from events_refuel as r, locations as l, vehicles v where r.location_id=l._id and r.vehicle_id=v._id order by r.time DESC", null);
      startManagingCursor(histcursor);

      String [] COLS = { "datestr", "town_name", "vehicle_id" , "gals", "miles"};
      int[] TO = { R.id.col1, R.id.col2, R.id.col3, R.id.col4, R.id.col5 };
      SimpleCursorAdapter adapter = new SimpleCursorAdapter(this,R.layout.item,histcursor,COLS,TO);
      adapter.setViewBinder(new ChgSimple());
      setListAdapter(adapter);
      
   }
   class ChgSimple implements SimpleCursorAdapter.ViewBinder {
      public boolean setViewValue(View view, Cursor cursor, int columnIndex) {
         boolean retval = false;
         TextView tv = (TextView) view;
         if ( columnIndex==5) {
            tv.setText( Float.toString(cursor.getFloat(5)) );
            retval=true;
         }
         return retval;
      }
   }
/*   private class OnItemClickListener implements OnClickListener{           
       private int mPosition;
       OnItemClickListener(int position){
               mPosition = position;
       }
       @Override
       public void onClick(View arg0) {
               Log.v("TAG", "onItemClick at position" + mPosition);                      
       }               
   } */
	private AlertDialog alertDialog;
	@Override
	protected void onListItemClick(ListView l, View v, int position, long id) {
        Log.v("TAG", "onItemClick at id=" + id);                      
		alertDialog = new AlertDialog.Builder(this).create();
	    alertDialog.setTitle("Edit?");
	    alertDialog.setMessage("You just clicked the item at row #" + String.valueOf(position+1));
	    alertDialog.setButton("OK", new DialogInterface.OnClickListener() {
	    public void onClick(DialogInterface dialog, int which) {
	        return;
	    } }); 
        alertDialog.show();
		// TODO Auto-generated method stub
		super.onListItemClick(l, v, position, id);
	}
}