package com.example.fueltrak20;

import java.util.Date;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.TextView;
import com.example.fueltrak19.R;

public class VehicleMgr extends Activity {
	 
	 final String[] COLORS = { "red", "green", "blue", "black", "white", "grey", 
			 "silver", "gold","brown", "tan", "maroon", "purple", "orange", "yellow" };
	 final String[] MAKES = {  "Acura", "AlfaRomeo", "AMC", "Audi", "Bentley", "BMW", 
			 "Bugatti", "Buick", "Cadillac", "Chevrolet", "Chrysler", "Citro�n",  
			 "Datsun", "DeSoto", "Dodge", "Eagle", "Fiat", "Ford", "GM", "GMC", "Honda", 
			 "Hummer", "Hyundai", "Infiniti", "Jaguar", "Kia", "Lamborghini", "LandRover", "Lexus", 
			 "Lincoln", "Lotus", "Maserati", "Mazda", "McLaren", "MercedesBenz", "Mercury", 
			 "MINI", "Mitsubishi", "Nissan", "Nova", "Oldsmobile", "Packard", "PierceArrow", 
			 "Plymouth", "Pontiac", "Porsche", "Reliant", "Renault", "Rolls-Royce", "Saab", 
			 "Saturn", "Scion", "Speedster", "Stanley", "Studebaker", "Stutz", "Subaru", "Suzuki", 
			 "Toyota", "Volkswagen", "Volvo", "Willys", "Yugo"			 
			 };

// constants used with visual elements (TextView for fields we hide to keep display simpler)
	 protected static final int INVISIBLE = 4;
     protected static final int VISIBLE = 0;
	 protected static final int GONE = 8;

	 // screen views
     protected TextView InputCLR;  // NEW button
     protected TextView InputDEL;  // DEL button
     protected TextView EnterData;  //SAVE button
     protected TextView CancelBtn;  //EXIT button
     
     protected EditText InputVEHNAME;
     protected EditText InputVEHYEAR ;
     protected AutoCompleteTextView InputVEHMAKE;
     protected EditText InputVEHMODEL ;

     protected AutoCompleteTextView InputVEHCOLOR;
     protected EditText InputVEHPLATE;
     protected EditText InputVEHODOMETER ;
     protected TextView  InputVEHUNITS;
     protected EditText InputVEHCYLINDERS;

     protected TextView TxtViewVEHID;
     // serverkey and modtime not ready

     protected TextView InputVEHnext;
     protected TextView InputVEHprev;

    private int AddOrEdit=1; // assume edit mode
    private long currentVehicle;
	
	@Override
    public void onCreate(Bundle savedInstanceState) {
    	super.onCreate(savedInstanceState);
    	setContentView(R.layout.vehicle);
        final Context context=this;
// identify screen views
    	InputCLR = (TextView) findViewById(R.id.inp_clr );
        EnterData =(TextView) findViewById(R.id.VEH_save);
        InputDEL = (TextView) findViewById(R.id.inp_del);
        CancelBtn =(TextView) findViewById(R.id.VEH_cancel);

        InputVEHNAME = (EditText) findViewById(R.id.inputname );
        InputVEHYEAR = (EditText) findViewById(R.id.inputyear);
        InputVEHMAKE = (AutoCompleteTextView) findViewById(R.id.inputmakeAC);
        InputVEHMODEL = (EditText) findViewById(R.id.inputmodel );
        InputVEHCOLOR = (AutoCompleteTextView) findViewById(R.id.inputcolorAC);
        InputVEHPLATE = (EditText) findViewById(R.id.inputplate );
        InputVEHODOMETER = (EditText) findViewById(R.id.inputodometer);
        InputVEHUNITS = (TextView) findViewById(R.id.VEH_units);
        InputVEHCYLINDERS = (EditText) findViewById(R.id.inputcylinders );
        TxtViewVEHID = (TextView) findViewById(R.id.vehicle_dispID);
        ArrayAdapter<String> adapter1 = new ArrayAdapter<String> (this, android.R.layout.simple_dropdown_item_1line,COLORS);
        ArrayAdapter<String> adapter2 = new ArrayAdapter<String> (this, android.R.layout.simple_dropdown_item_1line,MAKES);
        InputVEHCOLOR.setAdapter(adapter1);
        InputVEHMAKE.setAdapter(adapter2);

        InputVEHnext = (TextView) findViewById(R.id.inputveh_next );
        InputVEHprev = (TextView) findViewById(R.id.inputveh_prev );
        
        displayVehicle(0); 

// CLICK NEW
        InputCLR.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				clrScreen();
				AddOrEdit=0;
			}
		});

// CLICK SAVE
        EnterData.setOnClickListener( 
        	new View.OnClickListener() { 
        		public void onClick(View v){	
       			/*
        			0	_id INTEGER PRIMARY KEY AUTOINCREMENT
        			1	 name TEXT
        			2	 year INTEGER
        			3	 make TEXT
        			4	 model TEXT
        			5	 plate TEXT
        			6	 cylinders INTEGER
        			7	 odometer DECIMAL
        			8	 units INTEGER
        			9	 color TEXT
        			10	 enabled BOOLEAN
        			11	 serverkey TEXT
        			12	 modtime INTEGER
	*/        			
        			ContentValues dbdata = new ContentValues();
        			int i=Home.vehicle.getId();
        			if(i!=currentVehicle){
        				i=i+1-1;
        			}
        			if(AddOrEdit==1){
        				dbdata.put("_id", Home.vehicle.getId());} 
        			dbdata.put("name",InputVEHNAME.getText().toString());
        			dbdata.put("year", Integer.valueOf("0"+InputVEHYEAR.getText().toString()));
        			dbdata.put("make",InputVEHMAKE.getText().toString());
        			dbdata.put("model",InputVEHMODEL.getText().toString());
        			dbdata.put("plate",InputVEHPLATE.getText().toString());
        			dbdata.put("cylinders",Integer.valueOf("0"+InputVEHCYLINDERS.getText().toString()));
        			dbdata.put("odometer",InputVEHODOMETER.getText().toString());
        			if("miles"==InputVEHUNITS.getText().toString()){
        				dbdata.put("units",0);} else {
        				dbdata.put("units",1);
        			}
        			dbdata.put("color",InputVEHCOLOR.getText().toString());
        			dbdata.put("enabled", 0);
        			dbdata.put("serverkey","");
            		  Date today = new Date();
               		  long msecs =  today.getTime();
        			dbdata.put("modtime", msecs);

        			Home.vehicle.add(dbdata,AddOrEdit);
       				clrScreen();currentVehicle=0;
//    		   		finish();
        		}
        	}        	
        );

// CLICK DEL
        InputDEL.setOnClickListener(new View.OnClickListener() {		
			@Override
			public void onClick(View v) {
	        	SharedPreferences prefs = getSharedPreferences("fueltrak",0);
	        	SharedPreferences.Editor ed = prefs.edit();
	        	ed.putInt("HidePos",0);
	        	ed.commit();
				Intent intent = new Intent(context,HideVehicle.class);
		   		startActivityForResult(intent,0);
				
			}
		});
// CLICK EXIT
            CancelBtn.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
		   		finish();
			}
		});
            
// CLICK NEXT
            InputVEHnext.setOnClickListener(new View.OnClickListener() {
    			@Override
    			public void onClick(View v) {
    				displayVehicle(Home.vehicle.movenext());
    			}
    		});

// CLICK PREV
            InputVEHprev.setOnClickListener(new View.OnClickListener() {
    			@Override
    			public void onClick(View v) {
    				displayVehicle(Home.vehicle.moveprev());
    			}
    		});
          
// CLICK UNITS
            InputVEHUNITS.setOnClickListener(new View.OnClickListener() {
    			@Override
    			public void onClick(View v) {
    				if(Home.vehicle.getUnitsDistance()){ //true=US
    					InputVEHUNITS.setText("km");
    					Home.vehicle.writeUnits(1+Home.vehicle.getUnits()/2);
    				}else{
    					InputVEHUNITS.setText("miles");
    					Home.vehicle.writeUnits(Home.vehicle.getUnits()/2);    					
    				}
    			}
    		});
          
	}        	
	public void onResume(){
		super.onResume();
		Home.vehicle.resume();
		displayVehicle(0);
	}

    public boolean onCreateOptionsMenu(android.view.Menu menu) {
    	super.onCreateOptionsMenu(menu);
    	menu.add(0,1,0,"About");
    	menu.add(0,2,0,"SyncRemote");
   	menu.add(0,3,0,"Hide");
    	return true;
    }    
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
    	switch (item.getItemId()) {
    	case 2:
    		startActivity(new Intent(this, Menu.class));
    		displayVehicle(0);
    		return true;
    	case 1: 
    		startActivity(new Intent(this, About.class));
    		return true;
    	case 3:
    		startActivity(new Intent(this, HideVehicle.class));
    	}
    	return false;
    }    

    public void clrScreen(){
		TxtViewVEHID.setText("");
		InputVEHNAME.setText("");
		InputVEHYEAR.setText("");
		InputVEHMAKE.setText("");
		InputVEHMODEL.setText("");
		InputVEHCOLOR.setText("");
		InputVEHPLATE.setText("");       					
		InputVEHODOMETER.setText("");
		InputVEHCYLINDERS.setText("");
		AddOrEdit=1;
    }

    public void displayVehicle(long i) { 
      	TxtViewVEHID.setText(Home.vehicle.getString("_id"));
      	InputVEHNAME.setText(Home.vehicle.getString("name"));
      	InputVEHYEAR.setText(Home.vehicle.getString("year"));
      	InputVEHMAKE.setText(Home.vehicle.getString("make"));
      	InputVEHMODEL.setText(Home.vehicle.getString("model"));
      	InputVEHCOLOR.setText(Home.vehicle.getString("color"));
      	InputVEHPLATE.setText(Home.vehicle.getString("plate"));
      	InputVEHODOMETER.setText(Home.vehicle.getString("odometer"));
      	if(Home.vehicle.getUnitsDistance()){
      		InputVEHUNITS.setText("miles"); }else {
      		InputVEHUNITS.setText("km");
      	}
      	InputVEHCYLINDERS.setText(Home.vehicle.getString("cylinders")); 
		TxtViewVEHID.setText(Home.vehicle.getString("_id"));
      	if(Home.vehicle.countShown()<2){  // decide to show NEXT BACK buttons
      		InputVEHnext.setVisibility(View.GONE);
      		InputVEHprev.setVisibility(View.GONE);}
      	else if(Home.vehicle.countShown()<3){
      		InputVEHnext.setVisibility(View.VISIBLE);
      		InputVEHprev.setVisibility(View.GONE);}
      	else{
      		InputVEHnext.setVisibility(View.VISIBLE);
      		InputVEHprev.setVisibility(View.VISIBLE);}
      	AddOrEdit=1;
    }

}

