package co.bh.offlinepw;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Build;
import android.util.Log;

import java.util.ArrayList;
import java.util.HashMap;


public class db extends SQLiteOpenHelper{

	public SQLiteDatabase db1;
	public HashMap<String,String> mem = new HashMap<String,String>(){{
		put("ok","1");
		put("ready","0");
	}};

	public db(Context cxt){
		super(cxt,"db1.db",null,5);
		Log.e("E","create class");
		try{
			db1 = this.getWritableDatabase();
			Log.e("E","getWritableDatabase");
			mem.put("ready","2");
			Log.e("E","ready=2");
		}catch(Exception e){ Log.e("E","ready=1");mem.put("ready","1"); }
	}

	@Override public void onConfigure(SQLiteDatabase db){
		super.onConfigure(db);
		Log.e("E","foreign_keys");
		if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.JELLY_BEAN){
			db.setForeignKeyConstraintsEnabled(true);
			db.disableWriteAheadLogging();
		}
	}

	@Override public void onOpen(SQLiteDatabase db){
		super.onOpen(db);
		if(Build.VERSION.SDK_INT<Build.VERSION_CODES.JELLY_BEAN)// backward compatibility
			if(!db.isReadOnly()){
				db.execSQL("PRAGMA foreign_keys=ON;");
				db.execSQL("PRAGMA journal_mode=DELETE;");
			}
	}

	@Override public void onCreate(SQLiteDatabase db){
		Log.e("E","db@onCreate start");
		try{
			//db.execSQL("PRAGMA foreign_keys=ON;");
			db.execSQL("CREATE TABLE `kv`( `k` TEXT NOT NULL UNIQUE, `v` TEXT NOT NULL );");
			db.execSQL("CREATE TABLE `cat`( `id` INTEGER PRIMARY KEY AUTOINCREMENT, `parent` INTEGER NOT NULL DEFAULT 0, `title` TEXT NOT NULL );");
			db.execSQL("CREATE TABLE `pw`( `cat` INTEGER, `title` TEXT NOT NULL, `user` TEXT NOT NULL DEFAULT '', `pw` TEXT NOT NULL, `totp` TEXT NOT NULL, `hint` TEXT NOT NULL, FOREIGN KEY(cat) REFERENCES cat(id) ON DELETE CASCADE);");
			db.execSQL("CREATE INDEX i_kv__k ON kv(k);");
			db.execSQL("INSERT INTO kv(k,v) VALUES('ready','10');");
		}catch(Exception e){e.printStackTrace();}
		Log.e("E","db@onCreate end");
	}

	@Override public void onUpgrade(SQLiteDatabase db,int Old,int New){
		Log.e("E","db@onUpgrade");
		if(Old<3){
			db.execSQL("ALTER TABLE `pw` ADD COLUMN `totp` TEXT NOT NULL DEFAULT '';");
		}
		if(Old<4){
			db.execSQL("PRAGMA foreign_keys=OFF;");
			db.beginTransaction();
			try{
				db.execSQL("ALTER TABLE `pw` RENAME TO `pw_old`;");
				db.execSQL("CREATE TABLE `pw`( `cat` INTEGER, `title` TEXT NOT NULL, `pw` TEXT NOT NULL, `totp` TEXT NOT NULL, `hint` TEXT NOT NULL, FOREIGN KEY(cat) REFERENCES cat(id) ON DELETE CASCADE);");
				db.execSQL("INSERT INTO `pw` SELECT * FROM `pw_old`;");
				db.execSQL("DROP TABLE `pw_old`;");
				db.setTransactionSuccessful();
			}finally{
				db.endTransaction();
				db.execSQL("PRAGMA foreign_keys=ON;");
			}
		}
		if(Old<5){
			try{ db.execSQL("ALTER TABLE `pw` ADD COLUMN `user` TEXT NOT NULL DEFAULT '';"); }catch(Exception ignored){}
		}
		onCreate(db);
	}

	public void exe(String query){
		int retry=6;
		boolean executed=false;
		while(!executed && --retry>0){
			try{
				db1.execSQL(query);
				executed=true;
			}catch(Exception e){// SQLiteDatabase.SQLITE_BUSY || SQLiteDatabase.SQLITE_LOCKED
				try{
					Thread.sleep(200);
				}catch(Exception ignored){}
			}
		}
	}
	public int ins(String table,String[] arr){
		if(arr.length%2==0){
			ContentValues cv=new ContentValues();
			for(int i=0;i<arr.length;i++){
				cv.put(arr[i],arr[++i]);
			}
			long res=-2;
			int retry=6;
			boolean executed=false;
			while(!executed && --retry>0){
				try{
					res=db1.insertWithOnConflict(table, null, cv, SQLiteDatabase.CONFLICT_IGNORE);
					executed=true;
				}catch(Exception e){
					try{
						Thread.sleep(200);
					}catch(Exception ignored){}
				}
			}
			return (int)res;
		}
		return -3;
	}
	public int upd(String table,ContentValues cv,String where,String[] wArgs){
		try{
			return db1.update(table,cv,where,wArgs);
		}catch(Exception e){
			return -2;
		}
	}
	public Cursor sel(String query){
		Cursor res=null;
		try{
			res=db1.rawQuery(query,null);
		}catch(Exception e){e.printStackTrace();}
		return res;
	}
	public String se1(String query){
		String out="";
		Cursor res=sel(query);
		if(res!=null){
			int count=0;
			try{
				count=res.getCount();
			}catch(Exception ignored){}
			if(count>0){
				if(res.moveToNext()){
					try{
						out=res.getString(0);
					}catch(Exception ignored){}
				}
			}
			res.close();
		}
		return out;
	}
	public HashMap<String,String> se1row(String query){
		HashMap<String,String> kv=new HashMap<>();
		Cursor res=sel(query);
		if(res!=null){
			if(res.getCount()>0){
				res.moveToFirst();
				int rows=res.getColumnCount();
				for(int i=0; i<rows; i++){
					String k="",v="";
					try{
						k=res.getColumnName(i);
						v=res.getString(i);
					}catch(Exception ignored){}
					if(!k.isEmpty())
						kv.put(k,v);
				}
				res.close();
			}
		}
		return kv;
	}
	public ArrayList<HashMap<String,String>> selrow(String query){
		ArrayList<HashMap<String,String>> arr=new ArrayList<>();
		Cursor res=sel(query);
		if(res!=null && res.getCount()>0){
			res.moveToFirst();
			do{
				HashMap<String,String> kv=new HashMap<>();
				int rows=res.getColumnCount();
				for(int i=0;i<rows;i++){
					String k="",v="";
					try{
						k=res.getColumnName(i);
						v=res.getString(i);
					}catch(Exception ignored){}
					if(!k.isEmpty())
						kv.put(k,v);
				}
				arr.add(kv);
			}while(res.moveToNext());
			res.close();
		}
		return arr;
	}

}
