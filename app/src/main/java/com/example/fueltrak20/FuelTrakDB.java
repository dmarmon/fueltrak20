package com.example.fueltrak20;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/*
 *  @author Jim Donovan / Doug Marmon
 *
 */
public class FuelTrakDB extends SQLiteOpenHelper {
	private static final String DATABASE_NAME = "fueltrak.db";
	private static final int DATABASE_VERSION = 22;
	
	/** Create a helper object for the Events database */
	public FuelTrakDB(Context ctx) {
		super(ctx, DATABASE_NAME, null, DATABASE_VERSION);
//		onUpgrade(db,12,20);
	}
	@Override
	public void onCreate(SQLiteDatabase db) {
		db.execSQL("CREATE TABLE vehicles (_id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT,year INTEGER, make TEXT, model TEXT, plate TEXT, cylinders INTEGER, odometer DECIMAL, units INTEGER, color TEXT, enabled BOOLEAN, serverkey TEXT, modtime INTEGER)");
		db.execSQL("CREATE TABLE events_refuel (_id INTEGER PRIMARY KEY AUTOINCREMENT, time INTEGER, gallons DECIMAL(9.2), miles DECIMAL(9.2), vehicle_id INTEGER, location_id INTEGER, fulltank byte,  odometer DECIMAL(9.2), units byte, rate FLOAT, price FLOAT, sale FLOAT, octane FLOAT)");
		db.execSQL("CREATE TABLE locations (_id INTEGER PRIMARY KEY AUTOINCREMENT, location_description TEXT NOT NULL, town_name TEXT NOT NULL, state_abbr TEXT NOT NULL, loc_latitude DECIMAL(12.8), loc_longitude DECIMAL(12.8))");
		db.execSQL("INSERT INTO vehicles (_id,name,enabled) VALUES (1,'Vehicle1',0)");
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
8	 units INTEGER
9	 color TEXT
10	 enabled BOOLEAN  0=shown  1=hidden
11	 serverkey TEXT
12	 modtime INTEGER
EVENTS REFUEL 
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
*/	}


	@Override
	public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
//		db.execSQL("DROP TABLE IF EXISTS events_refuel");
//		db.execSQL("DROP TABLE IF EXISTS vehicles");
//		db.execSQL("DROP TABLE IF EXISTS locations");
//		onCreate(db);
//		db.execSQL("INSERT INTO 'vehicles' VALUES(1,'Vehcile1','','','','','','','','','','','')");
	}

	public static void clear(SQLiteDatabase db){
		db.execSQL("delete from vehicles");
		db.execSQL("delete from events_refuel");
		db.execSQL("delete from locations");
		db.execSQL("INSERT INTO vehicles (_id,name,enabled) VALUES (1,'Vehicle1',0)");
	}
	//public static void replvehicle()

	public static void loadJimData(SQLiteDatabase db){
		db.execSQL("delete from vehicles");
		db.execSQL("delete from events_refuel");
		db.execSQL("delete from locations");
		// _id, year INTEGER(4), make TEXT, model TEXT, plate TEXT, engine_disp DECIMAL(5.1), cylinders INTEGER(2),hybrid BOOLEAN, airconditioner BOOLEAN, 
		// ... (continued)   shows BOOLEAN, odometer DECIMAL(9.2), units INTEGER, color TEXT NOT NULL)");
		db.execSQL("INSERT INTO 'vehicles' VALUES(1,'Blue',2005,'Honda','Accord','MA BV887A',4,67162,0,'Blue',0,0,0)");
//		db.execSQL("INSERT INTO 'vehicles' VALUES(2,'Green',2008,'Honda','CRV',' -',4,87365.1,0,'Green',0,0,0)");
//		db.execSQL("INSERT INTO 'vehicles' VALUES(3,'Rental',2010,'Chevy','Malibu','NH 820 9135',4,26853,0,'Green',0,0,0)");
//		db.execSQL("INSERT INTO 'vehicles' VALUES(4,'Corolla',2001,'Toyota','Corolla',' -',4,61000,3,'Silver',0,0,0)");
//		db.execSQL("INSERT INTO 'vehicles' VALUES(2,2006,'Toyota','Prius','MA K4571',3,4,1,0,1,43526,0,'black')");
//		db.execSQL("INSERT INTO 'vehicles' VALUES(3,2008,'Ford','Escape',' -',3.20000004768372,4,0,0,0,23543,0,'green')");
//		db.execSQL("INSERT INTO 'vehicles' VALUES(null,2010,'Porsche','Boxster',' -',3.41,6,0,0,0,3543,3,'red')");
//		db.execSQL("INSERT INTO 'vehicles' VALUES(4,1995,'Volkswagen','Beetle',' -',3.20000004768372,4,0,0,0,98876,3,'white')");
//		db.execSQL("INSERT INTO 'vehicles' VALUES(5,2003,'Ford','F-150','unregistered',3.20000004768372,6,0,0,1,'n/a')");
//		db.execSQL("INSERT INTO 'locations' VALUES(2,'Theater Mobile','Winch','MA',42.4549217224121,-71.1377639770508)");
//		db.execSQL("INSERT INTO 'locations' VALUES(3,'Evans, Irving Oil circle K','Warner','NH',42.4549227224121,-71.1377639790508)");
//		db.execSQL("INSERT INTO 'locations' VALUES(1,'other','no loc','-',0.0,0.0)");

		
//		db.execSQL("INSERT INTO 'events_refuel' VALUES(null,1279361379276, 7.18,  208.0,3,2,1,26853.1,0,28.9,2.899,20.81,87)");
//		db.execSQL("INSERT INTO 'events_refuel' VALUES(null,1279311379276, 0.0,     0.0,3,1,1,27062.2,0,00.0,2.799,37.00,91)");
		// the two entries above are for Chevy Malibu
		
//		db.execSQL("INSERT INTO 'events_refuel' VALUES(null,1272819832894, 12.9,  340.4,1,2,2,67145,0,25.6,3.039,39.21,87)");
//		db.execSQL("INSERT INTO 'events_refuel' VALUES(null,1273561833168, 13.671,358.0,1,1,2,67503,0,26.39,2.999,41.0,87)");
//		db.execSQL("INSERT INTO 'events_refuel' VALUES(null,1274662566555, 13.671,378.2,1,2,2,68612,0,26.18,2.999,41.0,87)");
//		db.execSQL("INSERT INTO 'events_refuel' VALUES(null,1278619800000, 12.27, 271.9,1,2,2,87630,0,21.7,2.799,38.0,89)");
//		db.execSQL("INSERT INTO 'events_refuel' VALUES(null,1274961899994, 12.33, 305.6,1,1,2,70012,0,24.79,2.899,35.0,87)");

//		db.execSQL("INSERT INTO 'events_refuel' VALUES(null,1273672320000, 11.00, 277.9,2,1,1,87812,0,25.26,2.999,32.98,87)");
//		db.execSQL("INSERT INTO 'events_refuel' VALUES(null,1273845240000, 10.04, 275.0,2,3,1,88004,0,27.39,2.809,28.10,87)");
//		db.execSQL("INSERT INTO 'events_refuel' VALUES(null,1273845840000, 11.36, 295.1,2,3,1,88252,0,25.98,2.799,31.78,87)");
//		db.execSQL("INSERT INTO 'events_refuel' VALUES(null,1274450100000, 12.34, 266.6,2,2,1,88582,0,21.60,2.999,37.0,89)");
//		db.execSQL("INSERT INTO 'events_refuel' VALUES(null,1275573360000, 12.76, 247.3,2,2,1,88907,0,19.38,2.989,37.0,87)");
//		db.execSQL("INSERT INTO 'events_refuel' VALUES(null,1276085040000, 11.73, 314.8,2,2,1,90136,0,26.84,2.899,34.0,89)");
//		db.execSQL("INSERT INTO 'events_refuel' VALUES(null,1276776240000, 12.33, 256.9,2,2,1,90382,0,20.84,2.839,35.0,87)");
//		db.execSQL("INSERT INTO 'events_refuel' VALUES(null,1276949050000,  9.15, 245.1,2,1,0,90628,0,26.79,2.779,25.43,91)");
//		db.execSQL("INSERT INTO 'events_refuel' VALUES(null,1278723958182, 12.33, 305.6,2,2,0,91000,0,24.79,2.999,35.0,87)");
	}

	public static void loadSampleData(SQLiteDatabase db){
		db.execSQL("delete from vehicles");
		db.execSQL("delete from events_refuel");
		db.execSQL("delete from locations");
/*		// VALUES id, year, make, model, plate, cylinders, odometer, units, color, enabled, serverkey, modtime
		db.execSQL("INSERT INTO 'vehicles' VALUES(1,'Nancy',2005,'Honda','A','MA ???',6,60606,0,'red',0,'',0)");
		db.execSQL("INSERT INTO 'vehicles' VALUES(2,'Karen',2008,'Honda','C','MA ???',4,40404,0,'black',0,'',0)");
		db.execSQL("INSERT INTO 'vehicles' VALUES(3,'Glenn',2010,'Chevy','B','NH ???',4,20202,0,'blue',0,'',0)");
		// _id, year INTEGER(4), make TEXT, model TEXT, plate TEXT, engine_disp DECIMAL(5.1), cylinders INTEGER(2),hybrid BOOLEAN, airconditioner BOOLEAN, 
		// ... (continued)   shows BOOLEAN, odometer DECIMAL(9.2), units INTEGER, color TEXT NOT NULL)");
		//db.execSQL("INSERT INTO 'vehicles' VALUES(1,2005,'Honda','A','MA ???',3,4,1,0,1,10000.0,0,'')");
		//db.execSQL("INSERT INTO 'vehicles' VALUES(2,2008,'Honda','C','MA ???',3.2,4,0,0,0,0000.0,0,'')");
		//db.execSQL("INSERT INTO 'vehicles' VALUES(3,2010,'Chevy','B','NH ???',2.3,4,0,0,0,5000.0,0,'')");
		//db.execSQL("INSERT INTO 'vehicles' VALUES(4,2001,'Toyota','Corolla','VT ???',0.0,4,0,0,0,61000,3,'')");

		db.execSQL("INSERT INTO 'locations' VALUES(2,'Theater Mobile','Winch','MA',42.4549217224121,-71.1377639770508)");
		db.execSQL("INSERT INTO 'locations' VALUES(1,'other','unknown','',0.0,0.0)");
		
		db.execSQL("INSERT INTO 'events_refuel' VALUES(null,1279361379276, 7.18,  208.0,3,2,1,26853.1,0,28.9,2.899,20.81,87)");
		//db.execSQL("INSERT INTO 'events_refuel' VALUES(null,1279311379276, 0.0,     0.0,3,1,1,27062.2,0,00.0,2.799,37.00)");
		// the two entries above are for Chevy Malibu
		
		db.execSQL("INSERT INTO 'events_refuel' VALUES(null,1272819832894, 12.9,  340.4,3,2,2,67145,0,25.6,3.039,39.21,87)");
		db.execSQL("INSERT INTO 'events_refuel' VALUES(null,1273672320000, 11.00, 277.9,2,3,1,87812,0,25.26,2.999,32.98,89)");

		db.execSQL("INSERT INTO 'events_refuel' VALUES(null,1281792720000, 13.365, 334.6,3,3,1,71358,0,25.0355,2.749,36.74,87)");

		db.execSQL("INSERT INTO 'events_refuel' VALUES(null,1275573360000, 12.76, 247.3,2,2,1,88907,0,19.38,2.989,37.0,89)");
		db.execSQL("INSERT INTO 'events_refuel' VALUES(null,1276085040000, 11.73, 314.8,2,2,1,90136,0,26.84,2.899,34.0,89)");
		db.execSQL("INSERT INTO 'events_refuel' VALUES(null,1276776240000, 12.33, 256.9,2,2,1,90382,0,20.84,2.839,35.0,87)");
		db.execSQL("INSERT INTO 'events_refuel' VALUES(null,1276949050000,  9.15, 245.1,2,1,1,90628,0,26.79,2.779,25.43,89)");
		db.execSQL("INSERT INTO 'events_refuel' VALUES(null,1278723958182, 12.33, 305.6,2,2,1,91000,0,24.79,2.999,35.0,91)");
		db.execSQL("INSERT INTO 'events_refuel' VALUES(null,1282998480000, 11.164, 273.9,2,4,1,93726,0,33.33,2.799,31.25,87)");
*/	}

}
