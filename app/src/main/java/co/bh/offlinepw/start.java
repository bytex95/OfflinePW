package co.bh.offlinepw;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import android.content.Context;
import android.database.Cursor;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class start extends AppCompatActivity{

	public Context cx = null;
	public db DB = null;

	@Override protected void onCreate(Bundle savedInstanceState){
		super.onCreate(savedInstanceState);
		setContentView(R.layout.start);
		cx = getApplicationContext();

		if(DB==null){
			try{
				DB=new db(cx);
			}catch(Exception e){e.printStackTrace();}
		}
		if(!DB.mem.containsKey("ok"))
			toast("Error: `mem` not loaded");
		if(KV("ready").isEmpty()){
			Cursor keys=DB.sel("select * from kv;");
			if(keys!=null && keys.getCount()>0){
				DB.mem.put("ready","9");// may success
				keys.moveToFirst();
				do{
					String k="",v="";
					try{
						k=keys.getString(0);
						v=keys.getString(1);
					}catch(Exception ignored){
						KV("ready","3");// is NOT success
					}
					if(!k.isEmpty())
						if(!KV(k,v))
							Log.e("E","Error while set mem["+k+"]");
				}while(keys.moveToNext());
				keys.close();
			}else KV("ready","2");
		}else toast("Error: !`db`");
		if(toInt(KV("ready"))<10)
			toast("error while load `kv`");

		//ArrayList<HashMap<String,String>> list=DB.selrow("");
		ScrollView sv2 = findViewById(R.id.sv2);
		LinearLayout cl1 = new LinearLayout(cx);
		cl1.setOrientation(LinearLayout.VERTICAL);
		for(int i=0;i<4;i++){
			CardView cv1 = new CardView(cx);
			cv1.setBackgroundColor(0xFF323232);
			CardView.LayoutParams cv1lp = new CardView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,72);
			cv1lp.setMargins(0,8,0,0);
			cv1.setLayoutParams(cv1lp);
			cv1.setContentPadding(16,12,0,0);
			cv1.setOnClickListener(new View.OnClickListener(){@Override public void onClick(View v){
				toast("Clicked !");
			}});
			cv1.setForeground(selectableItemBg(cx));
			LinearLayout cl2=new LinearLayout(cx);
			cl2.setOrientation(LinearLayout.HORIZONTAL);
			ImageView ico1=new ImageView(cx);
			ico1.setLayoutParams(new ViewGroup.LayoutParams(48,48));
			ico1.setImageResource(R.drawable.folder);
			TextView txt1=new TextView(cx);
			LinearLayout.LayoutParams txt1lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,48);
			txt1lp.setMargins(24,0,0,0);
			txt1.setLayoutParams(txt1lp);
			txt1.setTextSize(18);
			txt1.setTextColor(0xFFCFCFCF);
			txt1.setText("Cyru55");
			txt1.setGravity(Gravity.CENTER_VERTICAL);
			cl2.addView(ico1);
			cl2.addView(txt1);
			cv1.addView(cl2);
			cl1.addView(cv1);
		}
		sv2.addView(cl1);
	}

	public Drawable selectableItemBg(Context cxt) {
		TypedValue outValue = new TypedValue();
		cxt.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, outValue, true);
		return ContextCompat.getDrawable(cxt, outValue.resourceId);
	}

	public int toInt(Object o){
		if(o instanceof Integer) return (int)o;
		if(o==null) return 0;
		if(o instanceof Boolean) return Boolean.TRUE.equals(o)?1:0;
		String str=toStr(o);
		if(str.isEmpty()) return 0;
		try{// max length 32bit integer = 10 chars
			Matcher m=Pattern.compile("\\-?(?!0)\\d{1,9}").matcher(str);
			if(m.find()){
				str=toStr(m.group(0));
			}else return 0;
		}catch(Exception e){return 0;}
		int out=0;
		try{
			out=Integer.parseInt(str);
		}catch(Exception ignored){}
		return out;
	}
	public String toStr(Object o){
		if(o instanceof String) return (String)o;
		if(o==null) return "";
		if(o instanceof Boolean) return Boolean.TRUE.equals(o)?"true":"false";
		if(o instanceof Integer||o instanceof Long) return String.valueOf(o);
		try{
			return o.toString();
		}catch(Exception ignored){}
		return "";
	}
	public String KV(String key){
		if(!key.isEmpty()&& DB!=null && DB.mem.containsKey("ok") && toInt(DB.mem.get("ready"))>9 && DB.mem.containsKey(key))
			return toStr(DB.mem.get(key));
		return "";
	}
	public boolean KV(String key,String val){
		if(!key.isEmpty()&& DB!=null && DB.mem.containsKey("ok") && toInt(DB.mem.get("ready"))>0){
			DB.mem.put(key,val);
			return true;
		}return false;
	}
	public void toast(String txt){
		Toast.makeText(cx,txt,Toast.LENGTH_LONG).show();
	}

}

/*
		AlertDialog.Builder adb=new AlertDialog.Builder(cxt)
			.setCancelable(false)
			.setIcon(android.R.drawable.ic_dialog_alert)
			.setTitle("")
			.setMessage(str)
			.setPositiveButton(R.string.base_alert_ok,ok_lis);
		if(cancel_lis!=null){
			adb.setNegativeButton(R.string.base_alert_cancel,cancel_lis);
		}
		AlertDialog ad=adb.create();
		F.ad_b.add(ad);
		ad.show();
*/