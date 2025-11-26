/**
 *  Locations of a refuel event
 *  
 *  initial stab at this class is simply to carry a description (which gas station)
 *  but longer term features will include stating which GPS coordinates are associated
 *  
 *  The Town/City and State attributes were only because there should be a few more attributes
 *  Maybe the "Brand" (like BP, Exxon/Mobil, Getty, and Gulf should also be associated?
 *  
 *  Possibility of "average price for regular gas (over past 60 days?)" should 
 *  be kept as well, maybe even the average prices for "special" and "premium" too
 *  
 */
package com.example.fueltrak20;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.content.ContentValues;
import android.content.Context;
 
/**
 * @author Jim Donovan
 * 
 */
public class Location {
	protected Cursor cursor;
	protected ContentValues dbdata;
	protected FuelTrakDB refueldb;
	protected SQLiteDatabase db;
	private int locationID; String locationDESCR; Float locationLAT; Float locationLONG; int i=0;

	public Location (Context ctx) {
		  refueldb = new FuelTrakDB(ctx);  //connect to db
	      db = refueldb.getWritableDatabase();
	      cursor=db.rawQuery("select * from locations order by _id", null);
	      cursor.moveToFirst();
	      //int cnt=cursor.getCount();
		
	}

/*
0  	_id INTEGER PRIMARY KEY AUTOINCREMENT
1	descr TEXT NOT NULL 
2	town TEXT NOT NULL
3	st TEXT NOT NULL
4	lat DECIMAL NOT NULL
5	long DECIMAL NOT NULL)");
*/
	public void requery(){
		int vPOS=cursor.getPosition();
		cursor.requery();
		cursor.moveToPosition(vPOS);
	}	

	public String getString(String field){
		String retval="no data";
		int col = cursor.getColumnIndex(field);
		switch(col){
		case -1:  //bad column name
			break;
		case 1: case 2: case 3: // string
			retval=cursor.getString(col);
			break;
		case 4: case 5:  // Decimal
			retval=Float.toString(cursor.getFloat(col));
			break;
		default:
			retval=cursor.getString(col);
		}
		return retval;
	}

	public long movenext(){
		if(!cursor.moveToNext()){
			cursor.moveToFirst();}
		//String str=cursor.toString();
		//boolean noId=cursor.isNull(0);
		locationID=cursor.getInt(0);
		return locationID;
	}
	public long moveprev(){
		if(!cursor.moveToPrevious()){
			cursor.moveToLast();}
		locationID=cursor.getInt(0);
		return locationID;
	}
	public long moveto(long ID){
		if(locationID!=ID){i=0;
			while(movenext()!=ID && i<=cursor.getCount()){
				++i;
				locationID=cursor.getInt(0);}
		}
		if(locationID!=ID){
			cursor.isBeforeFirst();
			i=cursor.getPosition();
			return locationID=-1;}
		else{
			i=cursor.getPosition();
			return ID;}
	}
	public Cursor getCursor(){
		return cursor;
	}
	public int getId(){
		if(cursor.getPosition()<0 || cursor.getPosition()>cursor.getCount()-1){
			return -1;
		} else {
		return cursor.getInt(0);}
	}
	public String getDescription(){
		i=cursor.getColumnIndex("location_description");
		return cursor.getString(i);
	}
	public String getTown(){
		if(cursor.getPosition()<0 || cursor.getPosition()>cursor.getCount()-1){
			return "err";
		} else {
		  i=cursor.getColumnIndex("town_name");
		}
		return cursor.getString(i); 
		//return "test-JD"; 
	}	
	public String getState(){
		i=cursor.getColumnIndex("state_abbr");
		return cursor.getString(i);
	}
	public String getLat(){
		i=cursor.getColumnIndex("loc_latitude");
		return cursor.getString(i);
	}
	public String getLong(){
		i=cursor.getColumnIndex("loc_longitude");
		return cursor.getString(i);
	}

	public void add(ContentValues dbdata,int AddOrEdit){
       	long diditwork =0; //
		if (AddOrEdit==0) {diditwork = db.insert("locations", null, dbdata);}
		else {
			diditwork = db.replace("locations", null, dbdata);}
		requery();
	}
	public void writeDescr(String str){
		db.execSQL("update locations set descr=" + str + " where _id=" + getId());
		requery();
	}
	public void writeLat(Float latitude){
		db.execSQL("update locations set lat=" + latitude + " where _id=" + getId());
		requery();
	}
	public void writeLong(Float longitude){
		db.execSQL("update locations set long=" + longitude + " where _id=" + getId());
		requery();
	}
}

