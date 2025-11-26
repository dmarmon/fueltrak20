package com.example.fueltrak20;

import java.text.SimpleDateFormat;
import java.util.Date;

import com.example.fueltrak19.R;

import android.app.ListActivity;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
//import android.text.methodxx.KeyListener;
import android.util.Log;
import android.view.*;
import android.view.View.OnFocusChangeListener;
import android.widget.*;

public class Home extends ListActivity  {
//classes
	public static Vehicle vehicle;
	public static Event event;
//	public static Preferences Preferences;
//	public static Location location;       // JimD 7/11/2010 
	protected FuelTrakDB refueldb ;
    protected SQLiteDatabase db ;
    private Cursor events;
	public int editPosition;
	protected int screenUnits=0;
	protected Short AddOrEdit =0; //0=ADD 1=EDIT
	protected Long EventID; 
	protected long EditDATE;
//screen
    protected Button SaveBUTTON;
	protected TextView ClickTitle;
	protected TextView InputVEH;
	protected EditText InputODO;
	protected EditText InputODO2;
	protected LinearLayout PairODO;
	protected LinearLayout PairODO2;
	protected LinearLayout PairDATE;
//	protected TextView LabelODO2;
	protected TextView LabelTRIP;
	protected EditText InputTRIP;
	protected CheckBox TANK_check;
	protected TextView LabelGALS; 
	protected TextView LabelPRICE;
//	protected TextView LabelSALE;
//	protected TextView LabelDETAIL;
//	protected TextView outputCALC;
//	protected LinearLayout formDETAILS;
    protected EditText InputGALS;
    protected EditText InputPRICE;
    protected EditText InputSALE;
    protected EditText InputDATE;
//    protected EditText InputLOC;
	protected Button ClearBUTTON;
	protected TextView headerList;
//    protected EditText InputDATE2;         // debug only
//    protected EditText InputLOCID;         // debug
//    protected EditText InputOCTANE;
//    protected EditText octaneSELECT;

// constants used with visual elements (TextView for fields we hide to keep display simpler)
	protected static final int INVISIBLE = 4;
    protected static final int VISIBLE = 0;
	protected static final int GONE = 8;
	
// format control for fields
	protected static String ODOfmt="6";
	protected static String TRIPfmt="3";
	protected static String GALSfmt="2.1";
	protected static String PRICEfmt="1.3";
	protected static String SALEfmt="2.2";
	protected static String RATEfmt="2.1";
	

//preferences
	protected long VehicleID;
//	protected boolean defaultTrip = true; //true=focus on trip, false=focus on odometer
//	protected boolean defaultPrice = false; //true=focus on Price, false=focus on Sale
//	protected int defaultOdometer=0;    //false=noShowOdometer  true=useOdometer
//	protected int defaultCurrency=0; // US Dollar=0, Euro=1, BritishPounds=2, 
//	protected int defaultOctane=87;   // Regular=1, Special=2, Super=3,   >>>>>>?
//	protected int ShowFullOdometer=0;   // 1=show odometer 0=hide
	Float GALS=0f,PRICE=0f,SALE=0f,ODO=0f,ODO2=0f,TRIP=0f;
	
    public void onCreate(Bundle savedInstancesState) {
		super.onCreate(savedInstancesState);
		setContentView(R.layout.home);
		
	    vehicle= new Vehicle( this);
	    event=new Event(this);
//	    location= new Location (this);
	    
	    ClickTitle=(TextView) findViewById(R.id.title);
		SaveBUTTON = (Button) findViewById(R.id.calc_btn);
	    ClearBUTTON = (Button) findViewById(R.id.clear_btn);
	    InputVEH = (TextView) findViewById(R.id.inputveh );
	    InputODO = (EditText) findViewById(R.id.inputmiles);
	    InputODO2 = (EditText) findViewById(R.id.inputmiles2);
	    PairODO = (LinearLayout) findViewById(R.id.odometerpair);
        PairODO2=(LinearLayout) findViewById(R.id.odometerpair2);
	    PairDATE = (LinearLayout) findViewById(R.id.datepair);
        LabelTRIP=(TextView) findViewById(R.id.distLabel);
//        LabelGALS=(TextView) findViewById(R.id.volLabel);
        headerList=(TextView) findViewById(R.id.headerList);
	    InputTRIP = (EditText) findViewById(R.id.inputtrip);
//	    InputLOC = (EditText) findViewById(R.id.inputlocation);
	    TANK_check = (CheckBox) findViewById(R.id.fulltank);
	    InputGALS = (EditText) findViewById(R.id.inputgallons );
	    InputPRICE = (EditText) findViewById(R.id.inputprice);
	    InputSALE = (EditText) findViewById(R.id.inputsale);
	    InputDATE = (EditText) findViewById(R.id.inputdate);
        LabelGALS=(TextView) findViewById(R.id.volLabel);
        LabelPRICE=(TextView) findViewById(R.id.priceLabel);
	    
		refueldb = new FuelTrakDB(this);  //connect to db
	    db = refueldb.getWritableDatabase();
	    VehicleID=Preferences.getDefVeh(this);
//	   FuelTrakDB.startup(db); 
//	    SharedPreferences MyPref = getSharedPreferences("com.example.fueltrak_preferences",0);
//        VehicleID=MyPref.getLong("VehicleID", 0);
//        if(VehicleID==0){
//        	SharedPreferences.Editor ed = MyPref.edit();
        	//ed.putLong("LocationID", location.getId()); // JimD 7/11/2010 
//        	ed.putLong("VehicleID",1);
//        	ed.putInt("Odometer",1);  //0=noShow (just TRIP mileage)  1=Odometer includes full
//        	ed.commit();
//        	VehicleID=1;
//        }
//        defaultTrip=MyPref.getBoolean("Mileage", true); //true=odometer false=trip - initial focus
//        boolean ShowFullOdometer=MyPref.getBoolean("OPT_ODO",true); //0=don't show odometer
//        if(Preferences.getOdometer(this)){ShowFullOdometer=1;}else{ShowFullOdometer=0;};
//        defaultTrip=(defaultOdometer==0);
//        ShowFullOdometer=defaultOdometer;
        vehicle.moveto(VehicleID);
//	    location.moveto(1L);               // JimD 7/11/2010
	    
	    setListeners();
	}
	
	public void onResume(){
		super.onResume();
		displayScreen(0);
	}

	public void onPause(){
    	super.onPause();
    	Preferences.putDefVeh(this, vehicle.getId());
//    	SharedPreferences MyPref = getSharedPreferences("fueltrak",0);
//    	SharedPreferences.Editor ed = MyPref.edit();
    	//ed.putLong("LocationID", location.getId()); // JimD 7/11/2010 
//    	ed.putLong("VehicleID",vehicle.getId());
//    	ed.putBoolean("Mileage",defaultTrip);
//    	ed.putInt("Odometer",ShowFullOdometer);  //0=noShow (just TRIP mileage)  1=Odometer includes full
//    	ed.commit();
	}

// PICK EVENT FROM HISTORY LIST
	protected void onListItemClick(ListView l, View v, int position, long id) {
		super.onListItemClick(l, v, position, id);
		EventID=id;
		editPosition=position;
		edithistory(position);
	}

	public void setListeners(){
// Save  = ADD or UPDATE         (formerly, was the "GO" button, then "Calc" button ) 
        SaveBUTTON.setOnClickListener(new View.OnClickListener() {
		public void onClick(View v) {
			writeEvent(AddOrEdit); //0=ADD 1=EDIT
		}
	});
// CLEAR button:		
   ClearBUTTON.setOnClickListener(new View.OnClickListener() {
		public void onClick(View v) {
			displayScreen(0);
		}
	});

//VEHICLE BUTTON
    InputVEH.setOnClickListener(new View.OnClickListener() {
		public void onClick(View v) {
		   if(vehicle.countShown()>1){
			    events.close();
			   displayScreen(vehicle.movenext());
			   InputODO.setText(vehicle.getString("odometer"));
			   ClearBUTTON.setVisibility(View.VISIBLE);}
		   else{  //only one vehicle to see - can't show next
			    events.close();
				Log.d("vehicle",vehicle.movenext()+"");
				Log.d("vehicle2",vehicle.countAll()+"");
//				startActivity(new Intent(Home.this, VehicleMgr.class));
			}
		}
	});
		InputVEH.setOnLongClickListener(new View.OnLongClickListener() {
			public boolean onLongClick(View v) {
				events.close();
				startActivity(new Intent(Home.this, VehicleMgr.class));
//			displayScreen(0);
				return false;
			}
		});
		ClickTitle.setOnLongClickListener(new View.OnLongClickListener() {
			public boolean onLongClick(View v) {
				events.close();
				startActivity(new Intent(Home.this, Menu.class));
//			displayScreen(0);
				return false;
			}
		});

// MILEAGE - odometer and trip
    InputODO2.setOnKeyListener(new View.OnKeyListener(){
    	public boolean onKey(View v,int keyval,KeyEvent keyevnt ){
    		boolean retval=fmtctl(ODOfmt,(TextView) v,keyval,keyevnt);
    		if(keyevnt.getAction()==KeyEvent.ACTION_UP){ //set text color
    			ODO=Float.parseFloat("0"+InputODO.getText().toString());
    			ODO2=Float.parseFloat("0"+InputODO2.getText().toString());
    			if(ODO2-ODO<=0 || ODO2-ODO>999){
    				InputODO2.setTextColor(Color.RED);}
    			else{
    				InputODO2.setTextColor(Color.BLACK);}
    			};ODO2=0f; //chg in field detected by OnFocus
    		return retval;
    	}
    });
        InputODO2.setOnFocusChangeListener(new OnFocusChangeListener(){
        	public void onFocusChange(View v,boolean focus){if(focus||AddOrEdit==1)return;
        		float previous=ODO2;
       			ODO=Float.parseFloat("0"+InputODO.getText().toString());
       			ODO2=Float.parseFloat("0"+InputODO2.getText().toString());
       			float tmpTRIP=ODO2-ODO; //force update if clicked from TRIP to ODO
       			if(ODO2==0|| ODO2==previous )return; //
       			if((InputTRIP.length()==0 ||InputTRIP.hasFocus()) && tmpTRIP>0 && tmpTRIP<1000) {
       				TRIP=tmpTRIP;InputTRIP.setText(strDecpt(TRIP,TRIPfmt));}	      	   
        	}
        });
        InputTRIP.setOnKeyListener(new View.OnKeyListener(){
        	public boolean onKey(View v,int keyval,KeyEvent keyevnt ){
        		return fmtctl(TRIPfmt,(TextView) v,keyval,keyevnt);
        	}
        });
        InputTRIP.setOnFocusChangeListener(new OnFocusChangeListener(){
        	public void onFocusChange(View v,boolean focus){if(focus||AddOrEdit==1)return;
        		float previous=TRIP;
       			float ODO=Float.parseFloat("0"+InputODO.getText().toString());
       			TRIP=Float.parseFloat("0"+InputTRIP.getText().toString());
//       			ODO2=ODO+TRIP;
       			if(TRIP==0 || TRIP==previous)return;
       			if(InputODO2.length()==0 || InputODO2.hasFocus()){
       				InputODO2.setText(strDecpt(ODO+TRIP,ODOfmt));
       				InputODO2.setTextColor(Color.BLACK);}
        	}
        });
// VOLUME LABEL
        LabelGALS.setOnClickListener(new View.OnClickListener(){
      	public void onClick(View v) {
     		screenUnits=(screenUnits+2)%4;
     		if(AddOrEdit==1){ //redisplay from event
     			events.moveToPosition(editPosition);
     			Float volume=convt(1,events.getFloat(2),screenUnits); //2 is gallons
     			if (volume>0){InputGALS.setText(strDecpt(volume,GALSfmt));}
    			else {InputGALS.setText("");}
     			Float price=convt(-1,events.getFloat(10),screenUnits);
     			if (price>0){InputPRICE.setText(strDecpt(price,PRICEfmt));}
     			else {InputPRICE.setText("");}
    		}
     		if(0==screenUnits/2){
     			LabelGALS.setText("Gallons");
     			LabelPRICE.setText("Price/Gal");}
     		else {
     			LabelGALS.setText("Liters");
     			LabelPRICE.setText("Price/Liter");}
     	}
     	});
//GALS
        InputGALS.setOnKeyListener(new View.OnKeyListener(){
        	public boolean onKey(View v,int keyval,KeyEvent keyevnt ){
        		return fmtctl(GALSfmt,(TextView) v,keyval,keyevnt);
        	}
        });
        InputGALS.setOnFocusChangeListener(new OnFocusChangeListener(){
        	public void onFocusChange(View v,boolean focus){if(focus)return;
        		float previous=GALS;
        		PRICE=Float.parseFloat("0"+InputPRICE.getText().toString());
        		SALE=Float.parseFloat("0"+InputSALE.getText().toString());
        		GALS=Float.parseFloat("0"+InputGALS.getText().toString());
        		if(GALS==0 || GALS==previous)return;
        		if(PRICE>0 && (SALE==0||InputSALE.hasFocus())){
    				SALE=Float.parseFloat(strDecpt(PRICE*GALS,SALEfmt));
        			InputSALE.setText(strDecpt(SALE,SALEfmt));}
        		if((PRICE==0||InputPRICE.hasFocus()) && SALE>0){
        			PRICE=Float.parseFloat(strDecpt(SALE/GALS,PRICEfmt));
        			InputPRICE.setText(strDecpt(PRICE,PRICEfmt));}
        	}
        });
// PRICE 
        InputPRICE.setOnKeyListener(new View.OnKeyListener(){
        	public boolean onKey(View v,int keyval,KeyEvent keyevnt ){
        		return fmtctl(PRICEfmt,(TextView) v,keyval,keyevnt);
        	}
        });
        InputPRICE.setOnFocusChangeListener(new OnFocusChangeListener(){
         	public void onFocusChange(View v,boolean focus){if(focus)return;
         		float previous=PRICE;
        		PRICE=Float.parseFloat("0"+InputPRICE.getText().toString());
        		SALE=Float.parseFloat("0"+InputSALE.getText().toString());
        		GALS=Float.parseFloat("0"+InputGALS.getText().toString());
        		if(PRICE==0 || PRICE==previous)return;
        		if(GALS>0 && (SALE==0||InputSALE.hasFocus())){
        			SALE=Float.parseFloat(strDecpt(PRICE*GALS,SALEfmt));
        			InputSALE.setText(strDecpt(SALE,SALEfmt));}
        		if((GALS==0||InputGALS.hasFocus()) && SALE>0){
        			GALS=Float.parseFloat(strDecpt(SALE/PRICE,GALSfmt));
        			InputGALS.setText(strDecpt(GALS,GALSfmt));}
         	}
        });

// SALE - from price per unit and total volume (gallons or liters) JimD 6/26/2010
        InputSALE.setOnKeyListener(new View.OnKeyListener(){
        	public boolean onKey(View v,int keyval,KeyEvent keyevnt ){
        		return fmtctl(SALEfmt,(TextView) v,keyval,keyevnt);
        	}
        });
         InputSALE.setOnFocusChangeListener(new OnFocusChangeListener(){
          	public void onFocusChange(View v,boolean focus){if(focus)return;
          		float previous=SALE;
        		PRICE=Float.parseFloat("0"+InputPRICE.getText().toString());
        		SALE=Float.parseFloat("0"+InputSALE.getText().toString());
        		GALS=Float.parseFloat("0"+InputGALS.getText().toString());
        		if(SALE==0 || SALE==previous)return;
        		if(PRICE>0 && (GALS==0||InputGALS.hasFocus())){
    				GALS=Float.parseFloat(strDecpt(SALE/PRICE,GALSfmt));
    				InputGALS.setText(strDecpt(GALS,GALSfmt));}
        		if((PRICE==0||InputPRICE.hasFocus()) && GALS>0){
    			PRICE=Float.parseFloat(strDecpt(SALE/GALS,PRICEfmt));
      			InputPRICE.setText(strDecpt(PRICE,PRICEfmt));}
          	}
          });
	}
	
	private void displayScreen(long ID){ //ID argument is ignored
//	 	events=db.rawQuery("select * from events_refuel where  vehicle_id=" + vehicle.getId() + " order by time DESC", null);  //_id=18 and
	 	int vid=vehicle.getId();
	 	events=event.getCursor(vid);
	 	int x=events.getCount();
	 	x=x+1;
		 InputVEH.setText(vehicle.getString("name"));
		PairDATE.setVisibility(View.GONE);//PairODO.setVisibility(View.VISIBLE);
	    if (Preferences.getShowOdo(this)) {
			PairODO.setVisibility(View.VISIBLE);
			PairODO2.setVisibility(View.VISIBLE);} 
	    else {
			PairODO.setVisibility(View.INVISIBLE);
			PairODO2.setVisibility(View.INVISIBLE);}
	    if(events.getCount()>0){
	    	InputODO.setText(event.getOdometer(vid));
	    }
	    TANK_check.setChecked(true); 
	    
	    if(!Preferences.getShowOdo(this))InputTRIP.requestFocus(); else InputODO2.requestFocus();
	    if(AddOrEdit==1||ID==0){  //return from edit mode to add mode
//	    	InputODO.setVisibility(View.VISIBLE);
			InputODO2.setText("");        //defined above (from old value)
			InputTRIP.setText("");
			InputSALE.setText("");
			InputPRICE.setText("");
			InputGALS.setText("");
			TANK_check.setChecked(true);
			SaveBUTTON.setText("SAVE");
			AddOrEdit=0;
	    }
        if(vehicle.getUnitsDistance()){  // true is US
            LabelTRIP.setText("Trip Miles");
			LabelGALS.setText("Gallons");
            LabelPRICE.setText("Price/Gal");
            headerList.setText("   DATE    MILES   GALS    SALE      MPG   PRICE");        	
        } else {
            LabelTRIP.setText("Trip Kilometers");
            LabelGALS.setText("Liters");
            LabelPRICE.setText("Price/Liter");
            headerList.setText("   DATE        KM   LTRS    SALE    L/100km  PRC/L");
        }
		screenUnits=vehicle.getUnits();
    	showhistory();
	}
    private void showhistory() {
// 	   startManagingCursor(histcursor);
    	int eventPosition=events.getPosition(); //save position - cursor adapter will change 
    	String [] COLS = { "time", "miles", "gallons", "sale", "rate", "price","units","octane"};
    	int[] TO = { R.id.col1, R.id.col2, R.id.col3, R.id.col4, R.id.col5 , R.id.col6, R.id.col7,0};
    	SimpleCursorAdapter adapter = new SimpleCursorAdapter(this,R.layout.item,events,COLS,TO);
    	adapter.setViewBinder(new ChgSimple());
    	setListAdapter(adapter);
    	events.moveToPosition(eventPosition);
    }
    
       class ChgSimple implements SimpleCursorAdapter.ViewBinder {
       public boolean setViewValue(View view, Cursor cursor, int columnIndex) {
         boolean retval = false;
         TextView tv = (TextView) view;
//     	Float flt;
     	switch (columnIndex){ //note: columnIndex comes from cursor, not adapter
     	case 1:  //DATE
   			SimpleDateFormat formatter = new SimpleDateFormat("MM/dd");
   			String fmtdate = formatter.format(cursor.getLong(1));
   			tv.setText(fmtdate);
   			retval=true; break;
     	case 2:  //GALS 
        	tv.setText(strDecpt(convt(0,cursor.getFloat(2)),GALSfmt));
   			retval=true; break;
     	case 3:  //TRIP 
        	tv.setText(strDecpt(convt(2,cursor.getFloat(3)),TRIPfmt) );
   			retval=true; break;
     	case 11:  //SALE
    	 	tv.setText(strDecpt(cursor.getFloat(11),SALEfmt) );
    	 	retval=true; break;
      	case 9:  //MPG 
        	tv.setText(strDecpt(cursor.getFloat(9),RATEfmt));
        	if(cursor.getShort(6)==0){  //partial fill
        		tv.setText("PART");}
   			retval=true; break;
      	case 10: //PRICE
      		tv.setText(strDecpt(convt(-2,cursor.getFloat(10)),PRICEfmt));
      		retval=true;break;
     	default:
     	 } return retval;
       }
    }
     
    private void edithistory(int pos) {
    	events.moveToPosition(pos);
    	InputVEH.setText(vehicle.getString("name"));
		PairODO.setVisibility(View.GONE);PairDATE.setVisibility(View.VISIBLE);
//    	Convert distance in case vehicle has changed miles<->km but keep odometer??
    	InputTRIP.setText(strDecpt(convt(2,events.getFloat(3),screenUnits),TRIPfmt));
    	InputODO2.setText(strDecpt(events.getString(7),ODOfmt));
    	InputODO2.setTextColor(Color.BLACK);
    	//VOLUME no conversion - alter screen units
		InputGALS.setText(strDecpt(events.getString(2),GALSfmt));
    	InputSALE.setText(strDecpt(events.getFloat(11),SALEfmt));
    	InputPRICE.setText(strDecpt(events.getFloat(10),PRICEfmt));
		//set screen units to match  veh=distance event=vol
		screenUnits=vehicle.getUnits()%2 + 2*(events.getInt(8)/2); 
    	if(screenUnits/2==0){
    		LabelGALS.setText("Gallons");
            LabelPRICE.setText("Price/Gal");
    	}else {LabelGALS.setText("Liters");
            LabelPRICE.setText("Price/Liter");}
    	TANK_check.setChecked(events.getShort(6)!=0);
    	EditDATE = events.getLong(1);
    	Date dt = new Date(EditDATE);
    	SimpleDateFormat formatter = new SimpleDateFormat("yy-MM-dd");
    	String fmtdate = formatter.format(dt);
    	InputDATE.setText(fmtdate); 
    	
    	InputTRIP.requestFocus();
    	SaveBUTTON.setText("UPDATE");
    	AddOrEdit=1; //EDIT until call to displayScreen
   }

	protected void writeEvent(int addoredit){
		//calculate blank fields if p
		Long msecs;
    	if(addoredit==0) {  //ADD - current date
    		Date today = new Date();
       		msecs =  today.getTime();
       	} else { //EDIT - input date
    		String tmp = InputDATE.getText().toString();
    		SimpleDateFormat formatter = new SimpleDateFormat("yy-MM-dd");
    		Date edate = new Date();
    		try {edate = formatter.parse(tmp);
    			msecs = edate.getTime();}
    		catch(Exception e) {msecs=EditDATE;} //revert to original date
    	}
     	ContentValues values2 = new ContentValues();
     	if (addoredit==1) values2.put("_id", EventID); //replace
     	values2.put("time", Long.toString(msecs));
     	ODO=Float.parseFloat("0"+InputODO.getText().toString());
		ODO2=Float.parseFloat("0"+InputODO2.getText().toString());
		TRIP=Float.parseFloat("0"+InputTRIP.getText().toString());
		PRICE=Float.parseFloat("0"+InputPRICE.getText().toString());
		SALE=Float.parseFloat("0"+InputSALE.getText().toString());
		GALS=Float.parseFloat("0"+InputGALS.getText().toString());
     	if(TRIP==0 && ODO2>0)TRIP=ODO2-ODO;
     	if(ODO2==0 && TRIP>0)ODO2=ODO+TRIP;
     	if(GALS==0 && SALE>0 && PRICE>0)GALS=SALE/PRICE;
     	if(SALE==0 && GALS>0 && PRICE>0)SALE=GALS*PRICE;
     	if(PRICE==0 && SALE>0 && GALS>0)PRICE=SALE/GALS;
     	values2.put("miles",TRIP.toString());
     	values2.put("odometer",ODO2.toString());
     	values2.put("gallons", GALS.toString());
     	values2.put("sale",SALE.toString());
     	values2.put("price",PRICE.toString());
//        int locationID=1;
//        values2.put("location_id",locationID);

        values2.put("vehicle_id", vehicle.getId()); 
       	values2.put("fulltank", (TANK_check.isChecked()));
       	int units=vehicle.getUnits()%2 + ("Gallons"==LabelGALS.getText().toString()?0:2);
        values2.put("units",units);
       	long diditwork =0; //
       	if (TRIP>0 && GALS>0){
       		if (addoredit==0) {
       	       	vehicle.writeOdometer(ODO2.intValue());
       			diditwork = db.insertOrThrow("events_refuel", null, values2);}
       		if (addoredit==1) {diditwork = db.replaceOrThrow("events_refuel", null, values2);}
       	}else{return;}
       	events.requery();
    	AddOrEdit=0; //ADD
    	InputPRICE.setText("");
    	InputSALE.setText("");
    	InputGALS.setText("");
    	InputTRIP.setText("");
      	InputODO.setText(vehicle.getString("odometer"));
      	InputODO2.setText("");
        TANK_check.setChecked(true);
    	SaveBUTTON.setText("SAVE");
    	if(diditwork < 0) SaveBUTTON.setText("OOPS");
//		InputLOCID.setVisibility(View.VISIBLE);
    	fixRates(editPosition);
    	displayScreen(0);
	}
    private boolean fmtctl(String mask,TextView v,int keyval,KeyEvent keyevnt ){
    	if(keyevnt.getAction()==KeyEvent.ACTION_UP && v.getCurrentTextColor()==Color.WHITE){
    		try{Thread.sleep(400);}
    		catch(Exception e){Log.d("tag","sleep");}
    		v.setTextColor(Color.BLACK);
    		return false;}
    	boolean retval=false;
    	int s1=v.getSelectionStart();int s2=v.getSelectionEnd();
    	if(v.length()==s2-s1)return false; //all text selected
    	boolean isdigit=(keyval>6 && keyval<17); boolean isdecpt=(keyval==56); //read new key
    	int masklen=mask.length();int mafter=0;boolean mdecpt=false; // read mask
    	if(masklen==0 || keyval>56)return false; //no mask or special key
    	int mbefore=Integer.parseInt(mask.substring(0,1));
    	if(masklen>1){if(mask.substring(1,2).equals("."))mdecpt=true;}
    	if(masklen>2){mafter=Integer.parseInt(mask.substring(2,3));}
    	String txt= v.getText().toString(); int haslength=txt.length(); // read existing view
    	int locdecpt=txt.indexOf("."); boolean hasdecpt=(locdecpt!=-1);
    	int hasdigits=haslength-locdecpt-1; 
    	 retval=true; // if allowed, return false; true will ignore new key
    	if(!hasdecpt && hasdigits<mbefore && isdigit)retval=false;
    	if(!hasdecpt && mdecpt && isdecpt)retval=false;
    	if(hasdecpt && hasdigits<mafter && isdigit){retval=false;}
    	if(retval && keyevnt.getAction()==KeyEvent.ACTION_DOWN){
    		v.setTextColor(Color.WHITE);}    		
    	return retval;
    }
	
	public float convt( int measure, float val){
		return convt(measure,val,vehicle.getUnits());
    }
    public float convt( int measure, float val, int units){
    	//convert from units specified on event to units specified on screen
    	// measure  -1=price=(1/volume) 1=volume 2=distance 3=rate
    	// measure using distance units (for history display) -2=price  0=volume
    	int fromUnits=events.getInt(8),toUnits=units;
    	boolean fromDistance=(fromUnits%2==0); //true for US, false for metric
    	boolean fromVol=(fromUnits/2==0);
    	boolean toDistance=(toUnits%2==0); //true for US, false for metric
    	boolean toVol=(toUnits/2==0);
   	 	Float retval=val,gpl=0.264f, mpk=0.62137f;
    	if(measure==0){ //event listing - all units based on distance units
    		if(fromVol && !toDistance){ 
    			retval=val/gpl;}  // from gallons to liters
    		else if (!fromVol && toDistance){ 
    			retval=val*gpl;}
    	}else if(measure==1){
    		if(fromVol && !toVol){ //from gallons to liters
    			retval=val/gpl;}
    		else if(!fromVol && toVol) { // from liters to gallons
    			retval=val*gpl;}
    	}else if(measure==-1){
    		if(fromVol && !toVol){ //from $/gallons to $/liters
    			retval=val*gpl;}
    		else if(!fromVol && toVol) { // from $/liters to $/gallons
    			retval=val/gpl;}
    	}else if(measure==-2){
    		if(fromVol && !toDistance){ //from $/gallons to $/liters
    			retval=val*gpl;}
    		else if(!fromVol && toDistance) { // from $/liters to $/gallons
    			retval=val/gpl;}
    	}else if (measure>1){
    		if(fromDistance && !toDistance){ // from miles to km
    			if(measure==2) retval=val/mpk;
    			else {retval=100/val*mpk/gpl;}  // from MPG to L/100km
    		} else if (!fromDistance && toDistance){
    			if(measure==2) retval=val*mpk;
    			else {retval=100/(val*gpl/mpk);}}
    	}	
    	return retval;
    }
    public void fixRates(int pos){ // if veh distance units=US then mpg else l/100km
    	events.moveToPosition(pos);  //move to cursor position of edited event
    	float rate=0;
    	float sumgals=convt(0,events.getFloat(2)); // field 2 is volume
    	int summiles=(int) convt(2,events.getFloat(3));
    	// move down list summing partials until fulltank is found
    	while (events.moveToNext() && events.getInt(6)==0){  //field 6 is fulltank 0=part 1=full
			sumgals+=convt(0,events.getFloat(2)); // field 2 is volume
			summiles+=(int) convt(2,events.getFloat(3));
    	}  // found preceeding fulltank event
    	events.moveToPosition(pos); // move back to starting point
    	// move up list summing partials until full tank is found
    	while (events.getInt(6)==0 && events.moveToPrevious()){  //loop through all partials, until next fulltank
    		sumgals+=convt(0,events.getFloat(2)); // field 2 is volume
    		summiles+=(int) convt(2,events.getFloat(3));
    	}
    	// calculate and write rate
    	if(vehicle.getUnitsDistance() && sumgals>0){rate=summiles/sumgals;}
    	if(!vehicle.getUnitsDistance() && summiles>0){rate=100*sumgals/summiles;}
    	if(events.getPosition()<0)events.moveToPosition(pos);
	    String xsql="update events_refuel set rate=" + Float.valueOf(rate).toString() + " where _id=" + events.getInt(0);
	    db.execSQL(xsql);
	    if(pos==events.getPosition()){ //upper events may have included this event as partial
	    	sumgals=summiles=0;
	    	while(events.moveToPrevious()){ //move up the list summing - stop on full tank
	    		sumgals+=convt(0,events.getFloat(2)); // field 2 is volume
	    		summiles+=(int) convt(2,events.getFloat(3));
	    		if(events.getFloat(6)==1){ // fulltank - calculate, write, and done
	    	    	if(vehicle.getUnitsDistance() && sumgals>0){rate=summiles/sumgals;}
	    	    	if(!vehicle.getUnitsDistance() && summiles>0){rate=100*sumgals/summiles;}
	    		    xsql="update events_refuel set rate=" + Float.valueOf(rate).toString() + " where _id=" + events.getInt(0);
	    		    db.execSQL(xsql);
	    	    	break;}
	    	}
	    }
    }

    public String strDecpt(String in,String fmt){
    	float tmp=Float.parseFloat(in);
    	return strDecpt(tmp,fmt);
    }
    public String strDecpt(float in,String fmt){if(in==0)return "";
    	int loc=fmt.indexOf("."); int decpt=0;
    	if(loc>=0)decpt=Integer.parseInt("0"+fmt.substring(loc+1));
		int i= Float.valueOf(in*(float)Math.pow(10,decpt)+0.5f).intValue( );
		String intstr = Integer.toString(i); int len=intstr.length();
		if(decpt==0)return intstr;
		return intstr.substring(0,len-decpt)+"."+intstr.substring(len-decpt);
    }
    
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
    	super.onCreateOptionsMenu(menu);
    	menu.add(0,1,0,"About");
    	menu.add(0,2,0,"Set");
    	menu.add(0,6,0,"VehicleMgr");
    	menu.add(0,7,0,"Reset DB");
//    	SubMenu unitsMenu =menu.addSubMenu(0,3,0,"Odometer");
//    		unitsMenu.add(1,4,0,"FullOdometer");
//    		unitsMenu.add(1,5,0,"TripOnly");
//    		unitsMenu.setGroupCheckable(1, true, true); 
    	return true;
   } 
/*    public boolean onPrepareOptionsMenu(final Menu menu){
       	if(ShowFullOdometer==0){
       		menu.findItem(5).setChecked(true);} 
       	else {
       		menu.findItem(4).setChecked(true);}
    	return true;
    } */
    public boolean onOptionsItemSelected(MenuItem item) {
   	switch (item.getItemId()) {
   	case 1: //ABOUT
   		startActivity(new Intent(this, About.class));
   		return true;
   	case 2: //SET
   		startActivity(new Intent(this, Preferences.class));
   		return true;
   	case 4:
//   		ShowFullOdometer=1;
//   		defaultOdometer=1;
//		PairODO.setVisibility(View.VISIBLE);
//		InputODO2.setVisibility(View.VISIBLE);			
//		LabelODO2.setVisibility(View.VISIBLE);
    	return true;
   	case 5:
//   		ShowFullOdometer=0;
/*   		defaultOdometer=0;
		PairODO.setVisibility(View.INVISIBLE);
		InputODO2.setVisibility(View.INVISIBLE);			
		LabelODO2.setVisibility(View.INVISIBLE);*/
    	return true;
   	case 6: // to Vehicle Manager
	    events.close();
   		startActivity(new Intent(this, VehicleMgr.class));
   		return true;
   	case 7: //RESET DB
   		FuelTrakDB.clear(db);
	    vehicle.moveto(1);
   		vehicle.requery();
   		InputVEH.setText(vehicle.getString("name"));   		
   		displayScreen(0);
   		events.moveToPosition(1);
   		showhistory();
   		// THIS still isn't working (should reset the history display (show NO history!))
   		return true;
   }
   	return true;
   }    
}

