package com.example.fueltrak20;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.content.ContentValues;
import android.content.Context;
//import android.widget.SimpleCursorAdapter;
import java.util.Date;
import android.util.Log;

public class Vehicle  {
	protected Cursor cursor;
	protected Cursor listcursor;
	protected Cursor tempcursor;
	protected ContentValues dbdata;
	protected FuelTrakDB refueldb;
	protected SQLiteDatabase db;
	private int vID; String vMODEL; int vODOMETER;short vUNITS;int i=0;
	public Vehicle(Context ctx){

		  refueldb = new FuelTrakDB(ctx);  //connect to db
	      db = refueldb.getWritableDatabase();
	      listcursor=db.rawQuery("select * from vehicles order by _id", null);
	      if(listcursor.getCount()<1){  //must have at least one vehicle
	    	  db.execSQL("insert into vehicles ('name','enabled') VALUES ('Vehicle1',0)");
	    	  listcursor=db.rawQuery("select * from vehicles order by _id", null);
	    	  //listcursor.requery();
	      }
		  cursor=listcursor;  //db.rawQuery("select * from vehicles order by _id",null);
	}
/*
VEHICLES
0	_id INTEGER PRIMARY KEY AUTOINCREMENT
1	 name TEXT
2	 year INTEGER
3	 make TEXT 
4	 model TEXT
5	 plate TEXT
6	 cylinders INTEGER
7	 odometer DECIMAL 
8	 units INTEGER //0=US, +1 for km
9	 color TEXT
10	 enabled BOOLEAN 0=shown  1=hidden
11	 serverkey TEXT   //set by server on sync
12	 modtime INTEGER
*/
	public Cursor listcursor(){
		return listcursor;
	}
	public Cursor getCursor(){
		return cursor;
	}
	public long movenext(){
		if(!cursor.moveToNext()){
			cursor.moveToFirst();}
//		String str=cursor.toString();
		//boolean noId=cursor.isNull(0);
		vID=cursor.getInt(0);
		return vID;
	}
	public long moveprev(){
		if(!cursor.moveToPrevious()){
			cursor.moveToLast();}
		vID=cursor.getInt(0);
		return vID;
	}
	public void movetoPosition(int position){
		cursor.moveToPosition(position);
//		int i = getId();
	}
	public long moveto(long ID){
		if(vID!=ID){i=0;
			while(movenext()!=ID && i<=cursor.getCount()){
				++i;
				vID=cursor.getInt(0);}
		}
		if(vID!=ID){
			cursor.isBeforeFirst();
			return movenext();}
		else{
			i=cursor.getPosition();
			return ID;} 
	}
	public String sql(Integer vid){
		movetoPosition(vid);
		String temp=getId()+",'"+getString("name")+"',"+getInt("year")+",'"+getString("make")
				+"','"+getString("model")+"','"+getString("plate")+"',"+getInt("cylinders")
				+","+getOdometer()+","+getInt("units")+",'"+getString("color")+"'";
		Log.d("vehicle sql=",temp);
		return temp;
	}
	public Integer getId(){
//		int i=cursor.getPosition();
//		i=cursor.getCount();
		if(cursor.getPosition()<0 || cursor.getPosition()>cursor.getCount()-1){
			return -1;
		} else {
//			i=i;
		return cursor.getInt(0);}
	}
	public int getPosition(){
		return cursor.getPosition();
	}
	public String getString(String field){
		int col = cursor.getColumnIndex(field);
		if(col==-1)return "not found";
		Log.d("vehGetStr","fld="+field+" col="+col+" rows="+cursor.getColumnCount());
		Log.d("vehgetstr2",cursor.getColumnNames()[1]);
		String temp=""+cursor.getPosition();
		Log.d("vehGetStr3","cur pos "+temp);
		return cursor.getString(col);
	}
	public int getInt(String field){
		int col = cursor.getColumnIndex(field);
		if(col==1)return -1;
		if(col<0 || col>=cursor.getCount()){return -1;}
//		int i=getId();
//		i=cursor.getInt(7);
//		i=cursor.getInt(10);
		return cursor.getInt(col);
	}
	
	public Integer getOdometer(){
		return  cursor.getInt(7);
	}
	public int getUnits(){
		return cursor.getInt(8);
	}
	public boolean getUnitsDistance(){
		return (getUnits()%2==0); //true=US(miles) false=metric(km)
	}

	public void add(ContentValues dbdata,int AddOrEdit){
       	long diditwork =0; //
		if (AddOrEdit==0) {diditwork = db.insert("vehicles", null, dbdata);}
		else {
			diditwork = db.replace("vehicles", null, dbdata);}
		requery();
	}
	public void writeOdometer(int m){
		Date today = new Date();Long msecs =  0l;
		msecs =  today.getTime();
		db.execSQL("update vehicles set odometer=" + m + ",modtime="+msecs+" where _id=" + getId());
		requery();
	}
	public void writeUnits(int i){
		Date today = new Date();Long msecs =  0l;
		msecs =  today.getTime();
		db.execSQL("update vehicles set units=" + i + ",modtime="+msecs+" where _id=" + getId());
		requery();
	}
	public void requery(){
		int vPOS=cursor.getPosition();
		cursor.requery();
		if(vPOS==-1){cursor.moveToFirst();} else {cursor.moveToPosition(vPOS);}
//		int id=getId();
//		if(getId()==-1)cursor.moveToFirst();
//		id=getId();
		if(getId()==-1)cursor.moveToFirst();
		if(getInt("enabled")>0){movenext();}
	}
	public boolean hide(long id){
		if(cursor.getCount()>1){ // don't hide the last vehicle
			Date today = new Date();Long msecs =  0l;
			msecs =  today.getTime();
			db.execSQL("update vehicles set enabled=(1-enabled),modtime="+msecs+" where _id=" + id);
			movenext();
			listcursor.requery();
			requery();
			return true;}
		else{
			return false;
		}
	}
	public int countShown(){
		return cursor.getCount();
	}
	public int countAll(){
		return listcursor.getCount();
	}
	public String listvalues(int pos){
		listcursor.moveToPosition(pos);
		if(listcursor.isAfterLast()){return null;}
		StringBuilder str= new StringBuilder();
		int i=0;
		while(i<listcursor.getColumnCount()){
			if(i>0)str.append(",");
			str.append(listcursor.getString(i));
			i++;
		}
		return str.toString();
	}
	public int sync(String fld1,String fld2){  //fld1 is vehicle.idx (0 for new), fld2 are field values
		Integer  key=0,tmp=0,retval=0;
		if(fld1.length()<4){
			key=tmp.valueOf(fld1);}  // this is vid - used before serverkey is set?
		else{
		    tempcursor=db.rawQuery("select _id from vehicles where serverkey='"+fld1+"'", null);
			if (tempcursor.getCount()>0){
				tempcursor.moveToFirst();
				key=tempcursor.getInt(0);}   // this is vid from serverkey
			else {key=1;}
		}
//		int i=cursor.getCount();
//		i=listcursor.getCount();
		if(key>0){
//			Date today = new Date();Long msecs =  0l;
//			msecs =  today.getTime();
			db.execSQL("replace into vehicles VALUES ("+key+fld2+")");}  
		else{  //this happens when serverkey does not exist on this phone
			db.execSQL("insert into vehicles VALUES (null"+fld2+")");
			retval++;
		}
		cursor.requery();
		listcursor.requery();
//		i=cursor.getCount();
//		i=listcursor.getCount();
		return retval;
	}
	public void delete(){
		int ID=listcursor.getInt(0);
		db.execSQL("delete from vehicles where _id="+ID);
		listcursor.requery();
	}
	public void resume(){
		cursor.requery();
		int i=cursor.getPosition();
		if(i<0 || i>=cursor.getCount())cursor.moveToFirst();
	}
}