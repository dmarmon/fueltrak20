package com.example.fueltrak20;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLEncoder;
import java.util.Date;

//import com.msi.getwebpage.GetWebPage;




import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.example.fueltrak19.R;
//import android.database.Cursor;
//import android.database.sqlite.SQLiteDatabase;
//import android.content.Context;

public class Menu extends Activity{
	protected EditText InputShare;
	protected TextView PhoneIDview;
	protected TextView Results;
	protected String ShareCode="";
	protected String PhoneId="0";
	protected SharedPreferences prefs;
	protected Long msecs;
	protected FuelTrakDB refueldb ;
	protected SQLiteDatabase db ;
	protected Cursor vehcursor;
	protected Cursor eventcursor;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.menu);
//		Log.d("conn","createBundle");
	    prefs = getSharedPreferences("fueltrak",0);
        ShareCode=prefs.getString("ShareCode","");
        PhoneId=prefs.getString("UPId", "0");
        InputShare=(EditText) findViewById(R.id.InputShare);
        InputShare.setText(ShareCode);
        PhoneIDview=(TextView)findViewById(R.id.phoneid);
        PhoneIDview.setText("PhoneID="+PhoneId);
        Results=(TextView)findViewById(R.id.results);
        Results.setText("");
		Date today = new Date();msecs =  today.getTime();
		refueldb = new FuelTrakDB(this);  //connect to db
		db = refueldb.getWritableDatabase();

// setup handler for UPLOAD button
        Button btnUP = (Button) findViewById(R.id.ButtonUP);
        btnUP.setOnClickListener(new View.OnClickListener() {
           public void onClick(View arg0) {
               ShareCode=InputShare.getText().toString();
               SharedPreferences.Editor ed = prefs.edit();
               ed.putString("ShareCode",ShareCode);
               ed.commit();
			   Log.d("btnUP",ShareCode);
			   new ConnRemoteUp().execute();
           }
        });
 // setup handler for DNLOAD button
        Button btnDN = (Button) findViewById(R.id.ButtonDN);
        btnDN.setOnClickListener(new View.OnClickListener() {
        	public void onClick(View arg0) {
                ShareCode=InputShare.getText().toString();
				Log.d("btnDN",ShareCode);
                new ConnRemoteDN().execute();
        	}
        });
//setup handler for EXIT button
        Button btnSYNC = (Button) findViewById(R.id.ButtonSYNC);
        btnSYNC.setOnClickListener(new View.OnClickListener() {
        	public void onClick(View arg0) {
        		Home.vehicle.requery();
         	   int i=Home.vehicle.getId();
         	   if(Home.vehicle.countShown()==0){
         		   Home.vehicle.hide(i);}
//         	   if(Home.vehicle.getInt("enabled")>0){
//        		   Home.vehicle.movenext();
//         	   }
         	   finish();
        	}
        });
//setup handler for ABOUT button
		Button btnABOUT=(Button) findViewById(R.id.ABOUTbutton);
		btnABOUT.setOnClickListener(new View.OnClickListener(){
			public void onClick(View arg0) {
//				events.close();
				TextView abouttext=(TextView) findViewById(R.id.abouttxt);
				abouttext.setText("This app is the toy of Jim and Doug");
//			displayScreen(0);
//				return false;
			}
		});
// setup handler for SET button
		Button btnSET=(Button) findViewById(R.id.SETbutton);
		btnSET.setOnClickListener(new View.OnClickListener(){
			public void onClick(View arg0) {
//				events.close();
				startActivity(new Intent(Menu.this, Preferences.class));
//			displayScreen(0);
//				return false;
			}
		});
	}

	private class ConnRemoteUp extends AsyncTask<Void,Void,Void> {
		@Override
		protected Void doInBackground(Void... voids) {
			vehcursor=Home.vehicle.listcursor();
			vehcursor.moveToPosition(-1);
			Integer vehptr=1; Integer eventptr=1;
			while(vehcursor.moveToNext()){
				Log.d("ConnRemUP1","cursor index r"+vehcursor.getPosition());
				if(vehcursor.getPosition()==vehcursor.getCount()){
					Log.d("ConnRemUP2","cursor index beyond cursor"+vehcursor.getPosition());
					return null;
				}
				Integer vid=Home.vehicle.getId();
				String vehsql=Home.vehicle.sql(vid);
				String urlstr= "vehUP|"+ShareCode+"|"+vehsql;
				Log.d("menu loop1",urlstr);
				String result="result "+SendRecv(urlstr);
				Log.d("menu vid ",vid+"");
				eventcursor=Home.event.getCursor(vid);
				eventcursor.moveToPosition(-1);
				while(eventcursor.moveToNext()){
					urlstr="eventUP|"+ShareCode+"|"+Home.event.sql(eventcursor.getPosition());
					Log.d("event loop ",urlstr);
					result="result "+SendRecv(urlstr);
				}
			}
			return null;
		}
		protected void onPostExecute(){
			Results.setText("Done UP: 999 SAME: 000 DN: done");
		}
	}
	private class ConnRemoteDN extends AsyncTask<Void,Void,Void> {
		@Override
		protected Void doInBackground(Void... voids) {
			vehcursor=Home.vehicle.listcursor();
			vehcursor.moveToPosition(-1);
//			Integer i=0;Integer j=0;
//			while(vehcursor.moveToNext()){
//				Integer vid=Home.vehicle.getId();
				String urlstr= "vehDN|"+ShareCode+"|0";
				Log.d("menu loop1",urlstr);
				String result=SendRecv(urlstr);
				Log.d("vehDN result len",""+result.length());
				String[] line=result.split("~");
				Integer size=line.length;
				Log.d("vehDN size",""+size);
				Integer ptr=0;
				while(ptr<size && line[ptr].length()>4){
					Log.d("ConnRemDN","ptr "+ptr+" "+size+" "+line[ptr]+"|");
					db.execSQL(line[ptr]);
					ptr++;
				}
				Log.d("menu DN veh result ",result+"");
//				eventcursor=Home.event.getCursor(vid);
//				eventcursor.moveToPosition(-1);
//				while(eventcursor.moveToNext()){

				urlstr="eventDN|"+ShareCode+"|0";
				Log.d("event loop ",urlstr);
				result=SendRecv(urlstr);
				Log.d("menu DN event",result);
				line=result.split("~");
				ptr=0;
				while(ptr<line.length && line[ptr].length()>4){
					db.execSQL(line[ptr]);
					ptr++;
				}
//				}
//				i++;j++;
//			}
			return null;
		}
		protected void onPostExecute(){
			Results.setText("Done UP: 999 SAME: 000 DN: done");
		}
	}
	public String SendRecv(String urlstr){
		try{
			URL url = new URL("http://dmarmon.com/fueltrak/fueltrak.php?q="+urlstr);
			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
			BufferedReader rd = new BufferedReader(new InputStreamReader(conn.getInputStream()));
//			Log.w("ConnUp","after BufferedReader");
			String line = "";String result="";
			String[] fields = new String[20];
			while ((line = rd.readLine()) != null) {
				Log.w("SendRecv","read "+line);
				result+=line;
				Log.w("SendRecv2","len= "+result.length());
			}
			Log.w("SendRecv3",""+result);
			return result;
		}
		catch (Exception e) {
			Exception j = e;
			Log.d("SendReceive except", j.getMessage(), j);
			return "exception"+j.getMessage();
		}
	}
	public void syncDN(String share, String phoneid){
		int dncount=0,addcount=0,stalecount=0,eventcount=0;
   		Home.event.cleardb();
/* 		sample request sent  ?q=1|doug|1283260479786|vehiclesDN
		sample reply received  1|,'Doug',2008,'Chrysler','Sebring','convertible',6,35000,0,'red',1,'1001',0 */
		String server=Preferences.getURL(this)+"fueltrak.php?q=";
		try {
  		  	String query=phoneid+"|"+share+"|"+msecs.toString()+"|vehiclesDN"; 
//  		  	String strurl=server+URLEncoder.encode(query,"UTF-8");
			String strurl="http://dmarmon.com/fueltrak/fueltrak.php?q=0|doug|0|vehiclesDN";
			URL url = new URL(strurl);
            //URLConnection conn = url.openConnection();
            //conn.setConnectTimeout(30000);
            HttpURLConnection http=(HttpURLConnection) url.openConnection();
            http.connect();
            InputStream is = http.getInputStream();
            
            // Get the response
            BufferedReader rd = new BufferedReader(new InputStreamReader(is));
            String line = "";
            String[] fields=new String[20];
            while ((line = rd.readLine()) != null) {
            	fields=parsereturn(line);
            	String test=fields[0];
            	if(fields[0].equals("VEHICLE"))addcount+=Home.vehicle.sync(fields[1], fields[2]);
            	if(test.equals("EVENT"))eventcount+=Home.event.sync(fields[1]+fields[2]);
            	dncount++;
              }
    	}
    	catch (Exception e)	{
    		Exception j=e;
			dncount=999;
    		Log.d("conn",j.toString());
 		}
    	stalecount=Home.vehicle.countAll()+addcount-dncount;
    	Results.setText("Done DN:"+dncount+" NEW:"+addcount+"  STALE:"+stalecount);
	}
	public String[] parsereturn(String line){
		int i=0,j=0,k=0;
		String[] retval=new String[20];
		while(i<line.length()){
			j=line.indexOf("|",i);
			if(j==-1)j=line.length();
			retval[k++]=line.substring(i,j);
			i=j+1;
		}
		return retval;
	}


}
