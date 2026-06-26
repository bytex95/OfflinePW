package co.bh.offlinepw;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintSet;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;

import android.content.Context;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class start extends AppCompatActivity{

	public db DB=null;

	@Override protected void onCreate(Bundle savedInstanceState){
		super.onCreate(savedInstanceState);
		setContentView(R.layout.start);

		DB=new db(this);
		if(!DB.mem.containsKey("ok"))
			toast("Error: `mem` not loaded");
		if(KV("ready").isEmpty()){
			Cursor keys=DB.sel("select * from kv;");
			if(keys!=null&&keys.getCount()>0){
				DB.mem.put("ready","9");// may success
				keys.moveToFirst();
				do{
					String k="", v="";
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

		Button btn_add=findViewById(R.id.btn_add);
		btn_add.setOnClickListener(view->{
			ConstraintLayout ol=new ConstraintLayout(this){{
				setId(ViewCompat.generateViewId());
				setLayoutParams(new ConstraintLayout.LayoutParams(-1,-1));
				setBackgroundColor(0xDD000000);
				setClickable(true);
			}};
			LinearLayout cl1=new LinearLayout(this){{
				setId(ViewCompat.generateViewId());
				setOrientation(LinearLayout.VERTICAL);
				setPadding(32,32,32,32);
				setLayoutParams(new LinearLayout.LayoutParams(-2,-2){{
					setMargins(16,16,16,16);
				}});
				GradientDrawable shape=new GradientDrawable();
				shape.setShape(GradientDrawable.RECTANGLE);
				shape.setColor(0xFF424242);
				shape.setCornerRadius(24f);
				if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.JELLY_BEAN)
					setBackground(shape);
			}};
			EditText inp1=new AppCompatEditText(this){{
				setSingleLine(true);
				setHint("Enter Folder Name");
			}};
			LinearLayout cl2=new LinearLayout(this){{
				setId(ViewCompat.generateViewId());
			}};
			Button btn1=new AppCompatButton(this){{
				setText("OK");
			}};
			Button btn2=new AppCompatButton(this){{
				setText("Cancel");
			}};
			cl1.addView(inp1);
			cl2.addView(btn1);
			cl2.addView(btn2);
			cl1.addView(cl2);
			ol.addView(cl1);
			ConstraintSet cset=new ConstraintSet();
			cset.clone(ol);
			cset.centerHorizontally(cl1.getId(),ConstraintSet.PARENT_ID);
			cset.centerVertically(cl1.getId(),ConstraintSet.PARENT_ID);
			cset.applyTo(ol);
			ViewGroup root=findViewById(android.R.id.content);
			root.addView(ol);
			btn2.setOnClickListener(v->root.removeView(ol));
			btn1.setOnClickListener(v->{
				String name=inp1.getText().toString();
				if(name.length()>2){
					String curr=KV("path");
					int exists=toInt(DB.se1("select id from cat where parent='"+curr+"' and title='"+name+"';"));
					if(exists==0){
						if(DB.ins("cat",new String[]{"parent",curr,"title",name})){
							root.removeView(ol);
							re_draw(this);
						}
					}
				}
				if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.JELLY_BEAN)
					inp1.setBackground(new GradientDrawable(){{
						setColor(Color.TRANSPARENT);
						setStroke(5,Color.RED);
					}});
			});
		});
		KV("path","0");
		re_draw(this);
	}

	public Drawable selectableItemBg(Context cx){
		TypedValue outValue=new TypedValue();
		cx.getTheme().resolveAttribute(android.R.attr.selectableItemBackground,outValue,true);
		return ContextCompat.getDrawable(cx,outValue.resourceId);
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
		}catch(Exception e){
			return 0;
		}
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
		if(!key.isEmpty()&&DB!=null&&DB.mem.containsKey("ok")&&toInt(DB.mem.get("ready"))>9&&DB.mem.containsKey(key))
			return toStr(DB.mem.get(key));
		return "";
	}

	public boolean KV(String key,String val){
		if(!key.isEmpty()&&DB!=null&&DB.mem.containsKey("ok")&&toInt(DB.mem.get("ready"))>0){
			DB.mem.put(key,val);
			return true;
		}
		return false;
	}

	public void toast(String txt){
		Toast.makeText(this,txt,Toast.LENGTH_LONG).show();
	}

	public void re_draw(Context cx){
		String curr=KV("path");
		ArrayList<HashMap<String,String>> list=DB.selrow("select id,title from cat where parent="+curr+";");
		ScrollView sv2=findViewById(R.id.sv2);
		sv2.removeAllViews();
		if(!list.isEmpty()){
			LinearLayout cl1=new LinearLayout(cx);
			cl1.setOrientation(LinearLayout.VERTICAL);
			for(HashMap<String,String> row:list){
				CardView cv1=new CardView(cx);
				cv1.setBackgroundColor(0xFF323232);
				LinearLayout.LayoutParams cv1p=new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,72){{
					setMargins(0,8,0,0);
				}};
				cv1.setLayoutParams(cv1p);
				cv1.setContentPadding(16,8,0,0);
				cv1.setOnClickListener(v->{
					KV("path",row.get("id"));
					re_draw(cx);
				});
				cv1.setForeground(selectableItemBg(cx));
				cv1.setOnLongClickListener(v1->{
					new MaterialAlertDialogBuilder(this)
						.setCancelable(false)
						.setIcon(android.R.drawable.ic_dialog_alert)
						.setTitle("Remove")
						.setMessage("Do you want to delete this folder & all of their children?")
						.setNegativeButton("Cancel",null)
						.setPositiveButton("OK",(di,i)->{
							DB.exe("delete from cat where id="+toInt(row.get("id"))+";");
							re_draw(cx);
						})
						.show();
					return false;
				});
				LinearLayout cl2=new LinearLayout(cx);
				cl2.setOrientation(LinearLayout.HORIZONTAL);
				ImageView ico1=new ImageView(cx);
				ico1.setLayoutParams(new ViewGroup.LayoutParams(48,48));
				ico1.setImageResource(R.drawable.folder);
				TextView txt1=new TextView(cx);
				LinearLayout.LayoutParams txt1p=new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,48);
				txt1p.setMargins(24,0,0,0);
				txt1.setLayoutParams(txt1p);
				txt1.setTextSize(18);
				txt1.setTextColor(0xFFCFCFCF);
				txt1.setText(toStr(row.get("title")));
				txt1.setGravity(Gravity.CENTER_VERTICAL);
				cl2.addView(ico1);
				cl2.addView(txt1);
				cv1.addView(cl2);
				cl1.addView(cv1,cv1p);
			}
			View spacer=new View(cx);
			spacer.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,800));
			cl1.addView(spacer);
			sv2.addView(cl1);
		}else toast("Empty !");
		HorizontalScrollView sv1=findViewById(R.id.sv1);
		sv1.removeAllViews();
		LinearLayout ll=new LinearLayout(cx);
		ll.setOrientation(LinearLayout.HORIZONTAL);
		if(curr.equals("0")){
			ll.addView(top_path(new HashMap<String,String>(){{ put("id","0");put("title","\uD83C\uDFE0"); }}));
		}else{
			list=new ArrayList<>();
			if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.M){// android 6+
				list=DB.selrow("WITH RECURSIVE path AS (SELECT id,parent,title FROM cat WHERE id="+curr+" UNION ALL SELECT t.id,t.parent,t.title FROM cat t JOIN path a ON t.id=a.parent) SELECT id,title FROM path;");
				if(list.isEmpty())
					toast("CTE query fail @"+Build.VERSION.SDK_INT);
			}else{// old devices not supports SQLite CTE recursive query
				String current=curr;
				while(!current.equals("0")){
					HashMap<String,String> row=DB.se1row("SELECT id,parent,title FROM cat WHERE id="+current+";");
					if(!row.isEmpty()){
						current=row.get("parent");
						list.add(row);
					}
				}
			}
			Collections.reverse(list);
			if(!list.isEmpty()){
				ll.addView(top_path(new HashMap<String,String>(){{ put("id","0");put("title","\uD83C\uDFE0"); }}));
				for(HashMap<String,String> row:list){
					ll.addView(top_path(row));
				}
			}else toast("Query result is empty");
		}
		sv1.addView(ll);
	}

	public Button top_path(HashMap<String,String> row){
		int id=toInt(row.get("id"));
		Button btn=new MaterialButton(this);
		btn.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,56){{ setMargins(4,0,0,0); }});
		btn.setPadding(12,12,12,12);
		btn.setMinWidth(0);
		btn.setMinimumWidth(0);
		btn.setText(row.get("title"));
		btn.setOnClickListener(v1->{
			KV("path",toStr(id));
			re_draw(this);
		});
		return btn;
	}

}
