package com.example.fueltrak20;

import com.example.fueltrak19.R;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.os.Bundle;
import android.preference.PreferenceActivity;
import android.preference.PreferenceManager;
 
public class Preferences extends PreferenceActivity {
	//Option names and default values
	private static final String OPT_ODO = "Odometer";
	private static final boolean ODO_FLAG = true;
	private static final String OPT_URL = "Server";
	private static final String SYNC_URL = "http://dmarmon.com/fueltrak";
			
   @Override
   protected void onCreate(Bundle savedInstanceState) {
      super.onCreate(savedInstanceState);
	      
   //   addPreferencesFromResource(R.xml.settings);
   }
   public static boolean getShowOdo(Context context){
	   return PreferenceManager.getDefaultSharedPreferences(context).getBoolean(OPT_ODO,ODO_FLAG);
   }
   public static String getURL(Context context){
	   return PreferenceManager.getDefaultSharedPreferences(context).getString("Server", SYNC_URL);
   }
   public static long getDefVeh(Context context){
	   return PreferenceManager.getDefaultSharedPreferences(context).getLong("Vehicle", 1);
   }
   public static void putDefVeh(Context context,int vid){
	   SharedPreferences prefs=PreferenceManager.getDefaultSharedPreferences(context);
	   Editor editor=prefs.edit();
	   editor.putLong("Vehicle", vid);
	   editor.commit();
	   return ;
   }

}