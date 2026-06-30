package co.bh.offlinepw;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatRadioButton;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintSet;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;

import android.content.Context;
import android.content.DialogInterface;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.util.Base64;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class start extends AppCompatActivity{

	public db DB=null;
	public String joke="hala-bia-inja_bia-inja__Bia-inja_Oonja-na";

	@Override protected void onCreate(Bundle savedInstanceState){
		super.onCreate(savedInstanceState);
		setContentView(R.layout.start);
		getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE,WindowManager.LayoutParams.FLAG_SECURE);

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
					if(!k.isEmpty()){
						Log.e("E",k+": "+v);
						if(!KV(k,v))
							Log.e("E","Error while set mem["+k+"]");
					}
				}while(keys.moveToNext());
				keys.close();
			}else KV("ready","2");
		}else toast("Error: !`db`");
		if(toInt(KV("ready"))<10)
			toast("error while load `kv`");

		Button btn_add=findViewById(R.id.btn_add);
		KV("path","0");
		String mjoke=KV("m_joke");

		ViewGroup root=findViewById(android.R.id.content);
		ConstraintLayout ol_first=new ConstraintLayout(this){{
			setId(ViewCompat.generateViewId());
			setLayoutParams(new ConstraintLayout.LayoutParams(-1,-1));
			setBackgroundColor(0xFF000000);
			setClickable(true);
		}};
		AppCompatEditText inp_mkey1=new AppCompatEditText(this){{
			setSingleLine(true);
			setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
			setHint("Enter Passphrase");
		}};
		AppCompatEditText inp_mkey2=new AppCompatEditText(this){{
			setSingleLine(true);
			setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
			setHint("Repeat same");
		}};
		AppCompatButton btn_ok=new AppCompatButton(this){{
			setText("OK");
		}};
		LinearLayout mkeyll=new LinearLayout(this){{
			setId(ViewCompat.generateViewId());
			setOrientation(LinearLayout.VERTICAL);
			setPadding(32,32,32,32);
			setLayoutParams(new LinearLayout.LayoutParams(-1,-2){{
				setMargins(32,0,32,0);
			}});
			pop_bg_radius(this);
			addView(inp_mkey1);
			if(mjoke.isEmpty())
				addView(inp_mkey2);
			addView(new LinearLayout(getContext()){{
				setId(ViewCompat.generateViewId());
				addView(btn_ok);
				addView(new AppCompatButton(getContext()){{
					setText("Cancel");
					setOnClickListener(v1->{if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.JELLY_BEAN)finishAffinity();finish();});
				}});
			}});
		}};
		ol_first.addView(mkeyll);
		center_it(ol_first,mkeyll);
		root.addView(ol_first);

		if(mjoke.isEmpty()){
			btn_add.setVisibility(View.GONE);
			btn_ok.setOnClickListener(v1->{
				String mkey1_str=toStr(inp_mkey1.getText());
				String mkey2_str=toStr(inp_mkey2.getText());
				if(mkey1_str.equals(mkey2_str)){
					if(mkey1_str.length()>29){
						byte[] salt=new byte[16];
						byte[] iv=new byte[16];
						SecureRandom rnd=new SecureRandom();
						rnd.nextBytes(salt);
						String salt_str=Base64.encodeToString(salt,Base64.NO_WRAP);
						KV("m_salt",salt_str);
						DB.ins("kv",new String[]{"k","m_salt","v",salt_str});
						rnd.nextBytes(iv);
						String iv_str=Base64.encodeToString(iv,Base64.NO_WRAP);
						KV("m_iv",iv_str);
						DB.ins("kv",new String[]{"k","m_iv","v",iv_str});
						Log.e("E","mkey1_str="+mkey1_str);
						byte[] key=crypt.deriveKey(mkey1_str,salt);
						Log.e("E","key="+key);
						String Enc=crypt.enc(joke,key,iv);
						Log.e("E","Enc="+Enc);
						KV("m_joke",Enc);
						if(!Enc.isEmpty() && DB.ins("kv",new String[]{"k","m_joke","v",Enc})>-1){
							btn_add.setVisibility(View.VISIBLE);
							alert("Now you can create new folders and write your passwords inside them.",(di,i)->{root.removeView(ol_first);},null);
						}
					}else alert("Passphrase should be more than 30 chars");
				}else alert("Both are NOT equal");
			});
			alert("⚠️ Your password will not be stored in the app, So if you forget it, Recovery is impossible!!");
		}else{
			btn_add.setOnClickListener(v1->{
				ConstraintLayout ol_isset=new ConstraintLayout(this){{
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
					pop_bg_radius(this);
				}};
				EditText inp_folder=new AppCompatEditText(this){{
					setSingleLine(true);
					setHint("Enter Folder Name");
				/*if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.JELLY_BEAN){
					setBackground(new GradientDrawable(){{
						setColor(Color.TRANSPARENT);
						setStroke(1,0xFFA0A0A0);
					}});
				}*/
				}};
				cl1.addView(inp_folder);
				cl1.addView(new LinearLayout(this){{
					setId(ViewCompat.generateViewId());
					addView(new AppCompatButton(getContext()){{
						setText("OK");
						setOnClickListener(v2->{
							String name=inp_folder.getText().toString();
							if(name.length()>2){
								String curr=KV("path");
								int exists=toInt(DB.se1("select id from cat where parent="+curr+" and title='"+safe_sql(name)+"';"));
								if(exists==0){
									if(DB.ins("cat",new String[]{"parent",curr,"title",name})>-1){
										root.removeView(ol_isset);
										re_draw(getContext());
									}
								}else alert("such Folder exists now!");
							}else{
								if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.JELLY_BEAN){
									inp_folder.setBackground(new GradientDrawable(){{
										setColor(Color.TRANSPARENT);
										setStroke(5,Color.RED);
									}});
								}
							}
						});
					}});
					addView(new AppCompatButton(getContext()){{
						setText("Cancel");
						setOnClickListener(v2->root.removeView(ol_isset));
					}});
				}});
				LinearLayout cl2=new LinearLayout(this){{
					setId(ViewCompat.generateViewId());
					setOrientation(LinearLayout.VERTICAL);
					setPadding(32,32,32,32);
					setLayoutParams(new LinearLayout.LayoutParams(-2,-2){{
						setMargins(16,16,16,16);
					}});
					pop_bg_radius(this);
					AppCompatEditText inp_card=new AppCompatEditText(getContext()){{
						setSingleLine(true);
						setHint("Enter Card Name");
					}};
					addView(inp_card);
					addView(new LinearLayout(getContext()){{
						setId(ViewCompat.generateViewId());
						addView(new AppCompatButton(getContext()){{
							setText("OK");
							setOnClickListener(v2->{
								String name=inp_card.getText().toString();
								if(name.length()>2){
									String curr=KV("path");
									int exists=toInt(DB.se1("select cat from pw where cat="+curr+" and title='"+safe_sql(name)+"';"));
									if(exists==0){
										if(DB.ins("pw",new String[]{"cat",curr,"title",name,"pw","","hint",""})>-1){
											root.removeView(ol_isset);
											re_draw(getContext());
										}
									}else alert("this Card name exists now!");
								}else{
									if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.JELLY_BEAN){
										inp_card.setBackground(new GradientDrawable(){{
											setColor(Color.TRANSPARENT);
											setStroke(5,Color.RED);
										}});
									}
								}
							});
						}});
						addView(new AppCompatButton(getContext()){{
							setText("Cancel");
							setOnClickListener(v2->root.removeView(ol_isset));
						}});
					}});
				}};
				LinearLayout clr=new LinearLayout(this){{
					setId(ViewCompat.generateViewId());
					setPadding(32,32,32,32);
					setLayoutParams(new LinearLayout.LayoutParams(-2,-2){{
						setMargins(16,16,16,16);
					}});
					pop_bg_radius(this);
					addView(new AppCompatTextView(getContext()){{
						setText("Create a");
						setTextColor(0xFF808080);
					}});
					addView(new AppCompatRadioButton(getContext()){{
						setText("Folder");
						setTextColor(0xFFABABAB);
						setOnClickListener(v2->{
							ol_isset.removeAllViews();
							ol_isset.addView(cl1);
							center_it(ol_isset,cl1);
						});
					}});
					addView(new AppCompatRadioButton(getContext()){{
						setText("Card");
						setTextColor(0xFFABABAB);
						setOnClickListener(v2->{
							ol_isset.removeAllViews();
							ol_isset.addView(cl2);
							center_it(ol_isset,cl2);
						});
					}});
				}};
				ol_isset.addView(clr);
				center_it(ol_isset,clr);
				root.addView(ol_isset);
			});
			String msalt=KV("m_salt");
			String miv=KV("m_iv");
			btn_ok.setOnClickListener(v1->{
				String mjoke_str=toStr(inp_mkey1.getText());
				if(mjoke_str.length()>29){
					byte[] salt=Base64.decode(msalt,Base64.DEFAULT);
					byte[] iv=Base64.decode(miv,Base64.DEFAULT);
					String Dec=crypt.dec(mjoke,crypt.deriveKey(mjoke_str,salt),iv);
					if(Dec.equals(joke)){
						root.removeView(ol_first);
						re_draw(getApplicationContext());
					}else alert("Passphrase is incorrect",(di,i)->{if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.JELLY_BEAN)finishAffinity();finish();},null);
				}else alert("Passphrase should be more than 30 chars");
			});
			re_draw(this);
		}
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

	public String safe_sql(String str){
		//if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.KITKAT) return str.replaceAll("[\\p{Cc}\\p{Co}\\p{Cn}]","");
		return str.replaceAll("[\\x00-\\x1F\\x7F-\\x9F\\x22\\x27]","");
	}
	public void toast(String txt){
		Toast.makeText(this,txt,Toast.LENGTH_LONG).show();
	}

	public void alert(String txt){ alert(txt,null,null); }
	public void alert(String txt,DialogInterface.OnClickListener ok,DialogInterface.OnClickListener cl){
		MaterialAlertDialogBuilder ad=new MaterialAlertDialogBuilder(start.this){{
			setCancelable(false);
			setIcon(android.R.drawable.ic_dialog_alert);
			//setTitle("");
			setMessage(txt);
			if(cl!=null)
				setNegativeButton("Cancel",cl);
			setPositiveButton("OK",ok);
		}};
		ad.show();
	}

	public void re_draw(Context cx){
		String curr=KV("path");
		ArrayList<HashMap<String,String>> folders=DB.selrow("select id,title from cat where parent="+curr+";");
		ScrollView sv2=findViewById(R.id.sv2);
		sv2.removeAllViews();
		LinearLayout cl1=null;
		boolean have_any_record=false;
		if(!folders.isEmpty()){
			have_any_record=true;
			cl1=new LinearLayout(cx){{
				setOrientation(LinearLayout.VERTICAL);
			}};
			for(HashMap<String,String> row:folders){
				cl1.addView(new CardView(cx){{
					setBackgroundColor(0xFF323232);
					setLayoutParams(new LinearLayout.LayoutParams(-1,72){{
						setMargins(0,8,0,0);
					}});
					setContentPadding(16,0,0,0);
					setForeground(selectableItemBg(cx));
					setOnClickListener(v1->{
						KV("path",row.get("id"));
						re_draw(cx);
					});
					setOnLongClickListener(v1->{
						alert(
							"Do you want to delete this folder & all of their children?",
							(di,i)->{
								DB.exe("delete from cat where id="+toInt(row.get("id"))+";");
								re_draw(cx);
							},
							(di,i)->{}
						);
						return false;
					});
					addView(new LinearLayout(cx){{// horizontal row
						addView(new AppCompatImageView(cx){{// icon
							setLayoutParams(new ViewGroup.LayoutParams(48,48));
							setImageResource(R.drawable.folder);
						}});
						addView(new AppCompatTextView(cx){{// text
							setLayoutParams(new LinearLayout.LayoutParams(-1,48){{
								setMargins(24,0,0,0);
							}});
							setTextSize(18);
							setTextColor(0xFFCFCFCF);
							setText(toStr(row.get("title")));
							if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.JELLY_BEAN_MR1)
								setTextDirection(TEXT_DIRECTION_LTR);
							setGravity(Gravity.CENTER_VERTICAL);
						}});
					}});
				}});
			}
		}
		ArrayList<HashMap<String,String>> cards=DB.selrow("select cat,title from pw where cat="+curr+";");
		if(!cards.isEmpty()){
			have_any_record=true;
			if(cl1==null){
				cl1=new LinearLayout(cx){{ setOrientation(LinearLayout.VERTICAL); }};
			}
			for(HashMap<String,String> row:cards){
				cl1.addView(new CardView(cx){{
					setBackgroundColor(0xFF363636);
					setLayoutParams(new LinearLayout.LayoutParams(-1,72){{
						setMargins(0,8,0,0);
					}});
					setContentPadding(16,0,0,0);
					setForeground(selectableItemBg(cx));
					setOnClickListener(v1->{
						//KV("path",row.get("id"));
						//re_draw(cx);
					});
					setOnLongClickListener(v1->{
						alert(
							"Do you want to delete this Card?",
							(di,i)->{
								//DB.exe("delete from cat where id="+toInt(row.get("id"))+";");
								//re_draw(cx);
							},
							(di,i)->{}
						);
						return false;
					});
					addView(new LinearLayout(cx){{// horizontal row
						addView(new AppCompatImageView(cx){{// icon
							setLayoutParams(new ViewGroup.LayoutParams(48,48));
							setImageResource(R.drawable.card);
						}});
						addView(new AppCompatTextView(cx){{// text
							setLayoutParams(new LinearLayout.LayoutParams(-1,48){{
								setMargins(24,0,0,0);
							}});
							setTextSize(18);
							setTextColor(0xFFCFCFCF);
							setText(toStr(row.get("title")));
							if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.JELLY_BEAN_MR1)
								setTextDirection(TEXT_DIRECTION_LTR);
							setGravity(Gravity.CENTER_VERTICAL);
						}});
					}});
				}});
			}
		}
		if(have_any_record){
			cl1.addView(new View(cx){{
				setLayoutParams(new LinearLayout.LayoutParams(-1,800));
			}});
			sv2.addView(cl1);
		}else toast("Empty !");

		HorizontalScrollView sv1=findViewById(R.id.sv1);
		sv1.removeAllViews();
		LinearLayout ll=new LinearLayout(cx);
		ll.setOrientation(LinearLayout.HORIZONTAL);
		if(curr.equals("0")){
			ll.addView(top_path(new HashMap<String,String>(){{ put("id","0");put("title","\uD83C\uDFE0"); }}));
		}else{
			ArrayList<HashMap<String,String>> list=new ArrayList<>();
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
		return new MaterialButton(this){{
			setLayoutParams(new LinearLayout.LayoutParams(-2,-1){{ setMargins(4,0,0,0); }});
			setPadding(16,8,16,8);
			setMinWidth(0);
			setMinimumWidth(0);
			setTextSize(18f);
			setText(row.get("title"));
			setOnClickListener(v1->{
				KV("path",toStr(row.get("id")));
				re_draw(getContext());
			});
		}};
	}

	public void center_it(ConstraintLayout cl,LinearLayout ll){
		ConstraintSet cset=new ConstraintSet();
		cset.clone(cl);
		cset.centerHorizontally(ll.getId(),ConstraintSet.PARENT_ID);
		cset.centerVertically(ll.getId(),ConstraintSet.PARENT_ID);
		cset.applyTo(cl);
	}

	public void pop_bg_radius(LinearLayout ll){
		if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.JELLY_BEAN){
			ll.setBackground(new GradientDrawable(){{
				setShape(GradientDrawable.RECTANGLE);
				setColor(0xFF424242);
				setCornerRadius(24f);
			}});
		}else{
			ViewCompat.setBackground(ll,new ColorDrawable(0xFF424242));
		}
	}

}
