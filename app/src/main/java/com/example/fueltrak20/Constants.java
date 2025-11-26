package com.example.fueltrak20;

import android.provider.BaseColumns;

public interface Constants extends BaseColumns {
	// a list of the tables in the DB
	public static final String TABLE1_NAME = "refuel_sysinfo";
	public static final String REFUEL_EVENTS = "events_refuel";
	public static final String VEHICLES = "vehicles";
	public static final String LOCATIONS = "locations";
	
	//columns in the refuel database
	public static final String TIME = "time";
	public static final String TRACKER = "tracker";

	public static final String VEHICLE_ID = "vehicle_id";
	public static final String GALLONS = "gallons";
	public static final String MILES = "miles";
	public static final String LOCATION_ID = "location_id";

	public static final String YEAR = "vehicle_year";	
	public static final String MAKE = "vehicle_make";
	public static final String MODEL = "vehicle_model";	
	public static final String PLATE = "vehicle_plate";	
	public static final String COLOR = "vehicle_color";	
	public static final String ENGINE_DISP = "vehicle_engine_disp";	
	public static final String CYLINDERS = "vehicle_cylinders";	
	public static final String HYBRID = "vehicle_hybrid";	
	public static final String AIRCONDITIONER = "vehicle_airconditioner";
	public static final String SHOWSINMAIN = "vehicle_shows";	
	public static final String VIN = "vehicle_vin";	

	public static final String LOCATION_DESC = "location_description";
	public static final String LOC_TOWN = "town_name";	
	public static final String LOC_ST = "state_abbr";
	public static final String LOC_LAT = "loc_latitude";
	public static final String LOC_LONG = "loc_longitude";
}

