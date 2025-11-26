package com.example.fueltrak20;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.content.ContentValues;
import android.content.Context;
//import android.widget.SimpleCursorAdapter;


public class Event {
	protected Cursor cursor;
	protected Cursor listcursor;
	protected Cursor tempcursor;
	protected ContentValues dbdata;
	protected FuelTrakDB refueldb;
	protected SQLiteDatabase db;
	public Event(Context ctx){

		  refueldb = new FuelTrakDB(ctx);  //connect to db
	      db = refueldb.getWritableDatabase();
	      listcursor=db.rawQuery("select * from events_refuel order by _id", null);
//	      cursor=db.rawQuery("select * from events_refuel where enabled=0 order by _id", null);
//	      cursor.moveToFirst();
	}
/*	EVENTS REFUEL 
	0	_id INTEGER PRIMARY KEY AUTOINCREMENT
	1	 time INTEGER
	2	 gallons DECIMAL(9.2)
	3	 miles DECIMAL(9.2)
	4	 vehicle_id INTEGER
	5	 location_id INTEGER
	6	 fulltank byte //0=partial 1=full
	7	 odometer DECIMAL(9.2)                      was INTEGER (JimD 7/11/2010)
	8	 units byte //bit1 distance bit2 volume; value 0=US 1=metric        (extra bits for currency!!?)
	9	 rate FLOAT
	10	 price FLOAT
	11	 sale FLOAT
	12	 octane FLOAT
	*/	
	public Cursor getCursor(int vid){
	      cursor=db.rawQuery("select * from events_refuel where vehicle_id="+vid+" order by time DESC", null);
	      cursor.moveToFirst();
	      return cursor;	
	}
	public int getID(){
		return cursor.getInt(0);
	}
	public int getcount(){
		return cursor.getCount();
	}
	public int count(int vid){
		cursor=getCursor(vid);
		return cursor.getCount();
	}
	public String getOdometer(int vid){
		cursor=getCursor(vid);
		return  cursor.getString(7);
	}
	public String listvalues(int pos){
		cursor.moveToPosition(pos);
		if(cursor.isAfterLast()){return null;}
		StringBuilder str= new StringBuilder();
		int i=0;
		while(i<cursor.getColumnCount()){
			if(i>0)str.append(",");
			str.append(cursor.getString(i));
			i++;
		}
		return str.toString();
	}
	public int sync(String datastring){
		db.execSQL("replace into events_refuel VALUES ("+datastring+")");
		return 1;
	}
	public void cleardb(){
		FuelTrakDB.loadSampleData(db);
}
	public String sql(Integer pos){
//		cursor=db.rawQuery("select * from events_refuel where vehicle_id="+vid+" order by _id", null);
		cursor.moveToPosition(pos);
		String temp=cursor.getInt(4)+","+cursor.getInt(0)+","+cursor.getInt(1)+","+cursor.getFloat(2)
				+","+cursor.getFloat(3)+","+cursor.getInt(6)+","+cursor.getFloat(7)+","+cursor.getInt(8)
				+","+cursor.getFloat(9)+","+cursor.getFloat(10)+","+cursor.getFloat(11);
		return temp;
	}
}
