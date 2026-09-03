package co.bh.offlinepw;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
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
import androidx.core.content.FileProvider;
import androidx.core.view.ViewCompat;

import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.drawable.ClipDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PersistableBundle;
import android.text.InputType;
import android.text.Layout;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.text.style.URLSpan;
import android.text.util.Linkify;
import android.util.Base64;
import android.util.Log;
import android.util.TypedValue;
import android.view.ActionMode;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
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

import org.bouncycastle.crypto.digests.SHA1Digest;
import org.bouncycastle.crypto.macs.HMac;
import org.bouncycastle.crypto.params.KeyParameter;
import org.bouncycastle.util.encoders.Base32;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class start extends AppCompatActivity{

	public db DB=null;
	public Handler H=null;
	public ViewGroup root;
	public ClipboardManager clipboard=null;
	public boolean prevent_back=false;
	public String joke="hala-bia-inja_bia-inja__Bia-inja_Oonja-na";

	@Override protected void onCreate(Bundle savedInstanceState){
		super.onCreate(savedInstanceState);
		setContentView(R.layout.start);
		getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE,WindowManager.LayoutParams.FLAG_SECURE);
		root=findViewById(android.R.id.content);

		getOnBackPressedDispatcher().addCallback(this,new OnBackPressedCallback(true){
			@Override public void handleOnBackPressed(){
				String curr=KV("path");
				if(prevent_back) return;
				if(curr.equals("0")){
					alert("Exit app ?",(di,i)->{if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.JELLY_BEAN)finishAffinity();finish();},(di,i)->{});
				}else{
					KV("path",DB.se1("select parent from cat where id="+curr+";"));
					re_draw();
				}
			}
		});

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
						KV("ready","6");// is NOT success
					}
					if(!k.isEmpty())
						if(!KV(k,v))
							Log.e("E","Error while set mem["+k+"]");
				}while(keys.moveToNext());
				keys.close();
			}else KV("ready","4");
		}else toast("Error: !`db`");
		if(toInt(KV("ready"))<10)
			toast("error while load `kv`");

		Button btn_add=findViewById(R.id.btn_add);
		KV("path","0");
		String mjoke=KV("m_joke");

		H=new Handler(Looper.getMainLooper());

		ConstraintLayout ol_first=new ConstraintLayout(this){{
			setId(ViewCompat.generateViewId());
			setLayoutParams(new LayoutParams(-1,-1));
			setPadding(32,32,32,32);
			setBackgroundColor(0xFF000000);
			setClickable(true);
		}};
		AppCompatEditText inp_mkey1=new AppCompatEditText(this){{
			setSingleLine(true);
			setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
			setLongClickable(false);
			setCustomSelectionActionModeCallback(new ActionMode.Callback(){
				public boolean onCreateActionMode(ActionMode mode, Menu menu){return false;}
				public boolean onPrepareActionMode(ActionMode mode, Menu menu){return false;}
				public boolean onActionItemClicked(ActionMode mode, MenuItem item){return false;}
				public void onDestroyActionMode(ActionMode mode){}
			});
			setHint("Enter Passphrase");
			setHintTextColor(0xFF889988);
			setTextColor(0xFFCCBBBB);
		}};
		AppCompatEditText inp_mkey2=new AppCompatEditText(this){{
			setSingleLine(true);
			setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
			setLongClickable(false);
			setTextIsSelectable(false);
			setHint("Repeat same");
			setHintTextColor(0xFF889988);
			setTextColor(0xFFCCBBBB);
		}};
		AppCompatButton btn_ok=new AppCompatButton(this){{
			setText("OK");
		}};
		LinearLayout mkeyll=new LinearLayout(this){{
			setId(ViewCompat.generateViewId());
			setOrientation(LinearLayout.VERTICAL);
			setPadding(32,32,32,32);
			setLayoutParams(new LayoutParams(-1,-2){{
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
		inp_mkey1.requestFocus();
		prevent_back=true;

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
						byte[] key=crypt.deriveKey(mkey1_str,salt);
						String Enc=crypt.enc(joke,key,iv);
						KV("m_joke",Enc);
						if(!Enc.isEmpty() && DB.ins("kv",new String[]{"k","m_joke","v",Enc})>-1){
							KV("m_key",mkey1_str);
							btn_add.setVisibility(View.VISIBLE);
							root.removeView(ol_first);
							prevent_back=false;
							alert("Now you can create new folders and write your passwords inside them");
						}
					}else alert("Passphrase should be more than 30 chars");
				}else alert("Both are NOT equal");
			});
			alert("⚠️ Your password will not be stored in the app\n\nSo if you forget it, Recovery is impossible!");
		}else{
			String msalt=KV("m_salt");
			String miv=KV("m_iv");
			btn_ok.setOnClickListener(v1->{
				String login_str=toStr(inp_mkey1.getText());
				if(login_str.length()>29){
					byte[] salt=Base64.decode(msalt,Base64.DEFAULT);
					byte[] iv=Base64.decode(miv,Base64.DEFAULT);
					String Dec=crypt.dec(mjoke,crypt.deriveKey(login_str,salt),iv);
					if(Dec.equals(joke)){
						KV("m_key",login_str);
						root.removeView(ol_first);
						prevent_back=false;
						re_draw();
					}else alert("Passphrase is incorrect",(di,i)->{if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.JELLY_BEAN)finishAffinity();finish();},null);
				}else alert("Passphrase should be more than 30 chars");
			});
			re_draw();
		}

		btn_add.setOnClickListener(v1->{
			ConstraintLayout ol_isset=new ConstraintLayout(this){{
				setId(ViewCompat.generateViewId());
				setLayoutParams(new LayoutParams(-1,-1));
				setBackgroundColor(0xDD000000);
				setClickable(true);
			}};
			LinearLayout cl1=new LinearLayout(this){{
				setId(ViewCompat.generateViewId());
				setOrientation(LinearLayout.VERTICAL);
				setPadding(32,32,32,32);
				setLayoutParams(new LayoutParams(-2,-2){{
					setMargins(16,16,16,16);
				}});
				pop_bg_radius(this);
			}};
			EditText inp_folder=new AppCompatEditText(this){{
				setSingleLine(true);
				setHint("Enter Folder Name");
				setHintTextColor(0xFF889988);
				setTextColor(0xFFCCBBBB);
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
							int exists=toInt(DB.se1("select 1 from cat where parent="+curr+" and title='"+safe_sql(name)+"';"));
							if(exists==0){
								if(DB.ins("cat",new String[]{"parent",curr,"title",name})>-1){
									prevent_back=false;
									root.removeView(ol_isset);
									re_draw();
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
					setOnClickListener(v2->{
						prevent_back=false;
						root.removeView(ol_isset);
					});
				}});
			}});
			LinearLayout cl2=new LinearLayout(this){{
				setId(ViewCompat.generateViewId());
				setOrientation(LinearLayout.VERTICAL);
				setPadding(32,32,32,32);
				setLayoutParams(new LayoutParams(-2,-2){{
					setMargins(16,16,16,16);
				}});
				pop_bg_radius(this);
				AppCompatEditText inp_card=new AppCompatEditText(getContext()){{
					setSingleLine(true);
					setHint("Enter Card Name");
					setHintTextColor(0xFF889988);
					setTextColor(0xFFCCBBBB);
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
								int exists=toInt(DB.se1("select 1 from pw where cat="+curr+" and title='"+safe_sql(name)+"';"));
								if(exists==0){
									if(DB.ins("pw",new String[]{"cat",curr,"title",name,"pw","","totp","","hint",""})>-1){
										prevent_back=false;
										root.removeView(ol_isset);
										re_draw();
									}else alert("First create a folder, then create a Card inside it",(di,i)->{root.removeView(ol_isset);},null);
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
						setOnClickListener(v2->{
							prevent_back=false;
							root.removeView(ol_isset);
						});
					}});
				}});
			}};
			LinearLayout clr=new LinearLayout(this){{
				setId(ViewCompat.generateViewId());
				setPadding(32,32,32,32);
				setLayoutParams(new LayoutParams(-2,-2){{
					setMargins(16,16,16,16);
				}});
				if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.JELLY_BEAN_MR1)
					setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
				pop_bg_radius(this);
				addView(new AppCompatTextView(getContext()){{
					setText("Create a");
					setTextColor(0xFF606060);
				}});
				addView(new AppCompatRadioButton(getContext()){{
					setText("Folder");
					setTextColor(0xFFBBBBBB);
					setOnClickListener(v2->{
						ol_isset.removeAllViews();
						ol_isset.addView(cl1);
						center_it(ol_isset,cl1);
					});
				}});
				addView(new AppCompatRadioButton(getContext()){{
					setText("Card");
					setTextColor(0xFFBBBBBB);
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
			prevent_back=true;
		});

		ActivityResultLauncher<String[]> picker;
		if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.KITKAT){
			picker=registerForActivityResult(
				new ActivityResultContracts.OpenDocument(),uri->{
					if(uri==null){ toast("Cancelled  :(");return; }
					try(InputStream in=getContentResolver().openInputStream(uri)){
						File db=getDatabasePath("db1.db");
						SQLiteDatabase.deleteDatabase(db);
						//new File(db.getPath()+"-journal").delete();
						//new File(db.getPath()+"-wal").delete();
						//new File(db.getPath()+"-shm").delete();
						try(OutputStream out=new FileOutputStream(db)){
							int n;byte[] buf=new byte[8192];
							while((n=in.read(buf))>0) out.write(buf,0,n);
						}
						alert("Database Restored Successfully",(di,i)->{
							if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.JELLY_BEAN)finishAffinity();finish();
						});
					}catch(IOException e){ toast("Restore failed !"); }
				}
			);
		}else picker=null;
		btn_add.setOnLongClickListener(v1->{
			DB.db1.close();
			DB.close();
			new MaterialAlertDialogBuilder(start.this){{
				setCancelable(false);
				setIcon(android.R.drawable.ic_dialog_info);
				setTitle("Do you want to backup whole database ?");
				setNegativeButton("Backup",(di,i)->{
					boolean ok=true;
					try{
						File db=getContext().getDatabasePath("db1.db");
						File exportDir=new File(getContext().getFilesDir(),"exports");
						if(!exportDir.exists()) exportDir.mkdirs();
						String fn=new SimpleDateFormat("yyMMdd_HHmmss",Locale.getDefault()).format(new Date()) + ".db";
						File exportFile=new File(exportDir,fn);
						try(FileChannel src=new FileInputStream(db).getChannel();
							FileChannel dst=new FileOutputStream(exportFile).getChannel() ){
							dst.transferFrom(src,0,src.size());
						}
						Uri cUri=FileProvider.getUriForFile(getContext(),getContext().getPackageName()+".fileprovider",exportFile);
						Intent shareIntent=new Intent(Intent.ACTION_SEND);
						shareIntent.setType("application/octet-stream");
						shareIntent.putExtra(Intent.EXTRA_STREAM,cUri);
						shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
						getContext().startActivity(Intent.createChooser(shareIntent,"Export"));
					}catch(Exception e){ok=false;}
					if(ok){
						alert("Database file saved successfully",(di2,i2)->{
							if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.JELLY_BEAN)finishAffinity();finish();
						});
					}
				});
				if(picker!=null)
					setPositiveButton("Restore",(di,i)-> picker.launch(new String[]{"*/*"}) );
			}}.show();
			return false;
		});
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
	public void copy_to_clipboard(String str,String toast_str){
		if(clipboard==null)
			clipboard=(ClipboardManager)getSystemService(Context.CLIPBOARD_SERVICE);
		if(clipboard!=null){
			ClipData clip=ClipData.newPlainText("text",str);
			if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.N){
				PersistableBundle extras=new PersistableBundle();
				extras.putBoolean(ClipDescription.EXTRA_IS_SENSITIVE,true);
				clip.getDescription().setExtras(extras);
			}
			clipboard.setPrimaryClip(clip);
			if(!toast_str.isEmpty())
				Toast.makeText(start.this,toast_str,Toast.LENGTH_SHORT).show();
		}
	}

	public void alert(String txt){ alert(txt,null,null); }
	public void alert(String txt,DialogInterface.OnClickListener ok){
		new MaterialAlertDialogBuilder(start.this){{
			setCancelable(false);
			setIcon(android.R.drawable.ic_dialog_alert);
			setMessage(txt);
			setPositiveButton("OK",ok);
		}}.show();
	}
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

	public void re_draw(){
		String curr=KV("path");
		ArrayList<HashMap<String,String>> folders=DB.selrow("select id,title from cat where parent="+curr+";");
		ScrollView sv2=findViewById(R.id.sv2);
		sv2.removeAllViews();
		LinearLayout cl1=null;
		boolean have_any_record=false;
		if(!folders.isEmpty()){
			have_any_record=true;
			cl1=new LinearLayout(start.this){{
				setOrientation(LinearLayout.VERTICAL);
			}};
			for(HashMap<String,String> row:folders){
				cl1.addView(new CardView(start.this){{
					setBackgroundColor(0xFF323232);
					setLayoutParams(new LinearLayout.LayoutParams(-1,-2){{
						setMargins(0,8,0,0);
					}});
					setContentPadding(16,0,0,0);
					setForeground(selectableItemBg(getContext()));
					setOnClickListener(v1->{
						KV("path",row.get("id"));
						re_draw();
					});
					setOnLongClickListener(v1->{
						alert(
							"Do you want to delete this folder & all of their children?",
							(di,i)->{
								DB.exe("delete from cat where id="+toInt(row.get("id"))+";");
								re_draw();
							},
							(di,i)->{}
						);
						return false;
					});
					addView(new LinearLayout(getContext()){{// horizontal row
						setGravity(Gravity.CENTER_VERTICAL);
						addView(new AppCompatImageView(getContext()){{// icon
							int icon_size=(int)(44*getResources().getDisplayMetrics().density);
							setLayoutParams(new ViewGroup.LayoutParams(icon_size,icon_size));
							setImageResource(R.drawable.folder);
						}});
						addView(new AppCompatTextView(getContext()){{// text
							setLayoutParams(new LinearLayout.LayoutParams(-1,-1){{
								setMargins(24,0,0,0);
							}});
							setTextSize(18);
							setTextColor(0xFFCFCFCF);
							setText(toStr(row.get("title")));
							setGravity(Gravity.CENTER_VERTICAL);
							if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.JELLY_BEAN_MR1)
								setTextDirection(TEXT_DIRECTION_LTR);
						}});
					}});
				}});
			}
		}
		ArrayList<HashMap<String,String>> cards=DB.selrow("select rowid,title,pw,totp,hint from pw where cat="+curr+";");
		if(!cards.isEmpty()){
			have_any_record=true;
			if(cl1==null)
				cl1=new LinearLayout(start.this){{ setOrientation(LinearLayout.VERTICAL); }};
			for(HashMap<String,String> row:cards){
				cl1.addView(new CardView(start.this){{
					setBackgroundColor(0xFF363636);
					setLayoutParams(new LinearLayout.LayoutParams(-1,-2){{
						setMargins(0,8,0,0);
					}});
					setContentPadding(16,0,0,0);
					setForeground(selectableItemBg(getContext()));
					setOnClickListener(v1->{
						ConstraintLayout ol_card=new ConstraintLayout(getContext()){{
							setId(ViewCompat.generateViewId());
							setLayoutParams(new ConstraintLayout.LayoutParams(-1,-1));
							setPadding(16,16,16,16);
							if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.JELLY_BEAN_MR1)
								setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
							setBackgroundColor(0xDD000000);
							setClickable(true);
						}};
						AppCompatEditText card_title=new AppCompatEditText(getContext()){{
							setSingleLine(true);
							setTextColor(0xFFBABABA);
							setInputType(InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
							setText(toStr(row.get("title")));
						}};
						AppCompatEditText card_pw=new AppCompatEditText(getContext()){{
							setSingleLine(true);
							setTextColor(0xFFBABABA);
							setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
							setLongClickable(false);
							setTextIsSelectable(false);
							String txt=toStr(row.get("pw"));
							if(txt.length()>0)
								setText(crypt.dec(txt,KV("m_key"),KV("m_salt"),KV("m_iv")));
							setCompoundDrawablesWithIntrinsicBounds(0, 0,R.drawable.copy,0);
							setOnTouchListener((v2,event)->{
								if(event.getAction()==MotionEvent.ACTION_UP){
									if(this.getCompoundDrawables()[2]!=null){// 0:left 1:top 2:right 3:bottom
										if(event.getRawX()>(this.getRight()-this.getCompoundDrawables()[2].getBounds().width())){
											copy_to_clipboard(this.getText().toString(),"Copied to clipboard !");
											v2.performClick();
											return true;
										}
									}
								}
								return false;
							});
						}};
						String totp_enc=toStr(row.get("totp"));
						final String totp_dec=totp_enc.length()>7?crypt.dec(totp_enc,KV("m_key"),KV("m_salt"),KV("m_iv")):"";
						AppCompatEditText card_totp=new AppCompatEditText(getContext()){{
							setSingleLine(true);
							setTextColor(0xFFBABABA);
							setInputType(InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
							setText(totp_dec);
						}};
						AppCompatButton totpb_old=new AppCompatButton(getContext()){{
							setLayoutParams(new LinearLayout.LayoutParams(0,-2,0.25f));
							setBackgroundColor(0xFF404040);
							setTextColor(0xFF000000);
						}};
						AppCompatButton totpb_curr=new AppCompatButton(getContext()){{
							setLayoutParams(new LinearLayout.LayoutParams(0,-2,0.5f));
							setTextSize(48f);
							setBackgroundColor(0xFF1F3822);
							setTextColor(0xFFA8E0B0);
						}};
						AppCompatButton totpb_next=new AppCompatButton(getContext()){{
							setLayoutParams(new LinearLayout.LayoutParams(0,-2,0.25f));
							setBackgroundColor(0xFF404000);
							setTextColor(0xFFFEFEBB);
						}};
						LinearLayout totpll=new LinearLayout(getContext()){{
							if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.JELLY_BEAN_MR1)
								generateViewId();
							setOrientation(LinearLayout.HORIZONTAL);
							setLayoutParams(new LinearLayout.LayoutParams(-1,-2));
							addView(totpb_old);
							addView(totpb_curr);
							addView(totpb_next);
						}};
						Runnable totp_run=new Runnable(){@Override public void run(){
							int ts=(int)Math.floorDiv(System.currentTimeMillis(),1000);
							int curr=ts/30;
							GradientDrawable track=new GradientDrawable(){{setColor(Color.TRANSPARENT);}};
							GradientDrawable fill=new GradientDrawable(){{setColor(0x2488FF88);}};
							LayerDrawable layer=new LayerDrawable(new Drawable[]{track, new ClipDrawable(fill,Gravity.LEFT,ClipDrawable.HORIZONTAL) });
							if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.JELLY_BEAN)
								card_totp.setBackground(layer);
							layer.getDrawable(1).setLevel(Math.toIntExact((long)(101-ts%30*3.33)) *100);
							String totp_old_txt=totp(totp_dec,curr-1);
							totpb_old.setText(totp_old_txt);
							totpb_old.setOnClickListener(v2->{ copy_to_clipboard(totp_old_txt,"✅  Copied");flash_btn(totpb_old); });
							String totp_curr_txt=totp(totp_dec,curr);
							totpb_curr.setText(totp_curr_txt);
							totpb_curr.setOnClickListener(v2->{ copy_to_clipboard(totp_curr_txt,"✅  Copied");flash_btn(totpb_curr); });
							String totp_next_txt=totp(totp_dec,curr+1);
							totpb_next.setText(totp_next_txt);
							totpb_next.setOnClickListener(v2->{ copy_to_clipboard(totp_next_txt,"✅  Copied");flash_btn(totpb_next); });
							H.postDelayed(this,1000);
						}};
						AppCompatEditText card_hint=new AppCompatEditText(getContext()){{
							setLayoutParams(new LinearLayout.LayoutParams(-1,-2));
							setTextColor(0xFFBABABA);
							setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE|InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
							setGravity(android.view.Gravity.TOP|android.view.Gravity.START);
							setLines(12);
							setMinLines(8);
							setMaxLines(16);
							setVerticalScrollBarEnabled(true);
							//setMovementMethod(ScrollingMovementMethod.getInstance());
							String txt=toStr(row.get("hint"));
							if(txt.length()>0){
								String hint=crypt.dec(txt,KV("m_key"),KV("m_salt"),KV("m_iv"));
								SpannableString spn=new SpannableString(hint);
								//setText(spn);
								Linkify.addLinks(spn,Linkify.WEB_URLS);
								for(URLSpan span: spn.getSpans(0, hint.length(), URLSpan.class))
									spn.setSpan(new ForegroundColorSpan(0xFFAAAAFF),spn.getSpanStart(span),spn.getSpanEnd(span),Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
								setText(spn);
								setOnTouchListener((v,ev)->{
									if(ev.getAction()==MotionEvent.ACTION_UP){
										v.performClick();
										AppCompatEditText et=(AppCompatEditText)v;
										int offset=et.getOffsetForPosition(ev.getX(),ev.getY());
										Layout layout=et.getLayout();
										if(layout==null) return false;
										int line=layout.getLineForOffset(offset);
										int l_start=layout.getLineStart(line);
										int l_end=layout.getLineEnd(line);
										String text=et.getText().subSequence(l_start, l_end).toString();
										Matcher m2=Pattern.compile("(https?://\\S+)").matcher(text);
										if(m2.find()){
											Log.e("__E","url: "+m2.group(1));
											alert("Open in browser ?",
												(di,i)->{getContext().startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(m2.group(1))));},
												(di,i)->{}
											);
											return true;
										}
									}
									return false;
								});
								//setOnClickListener(View::performClick);
							}
						}};
						AppCompatButton btn_ok=new AppCompatButton(getContext()){{
							setText("OK");
							setOnClickListener(v2->{
								ContentValues cv=new ContentValues();
								String title=toStr(card_title.getText());
								cv.put("title",title);
								String pw=toStr(card_pw.getText());
								String pw_enc=crypt.enc(pw,KV("m_key"),KV("m_salt"),KV("m_iv"));
								cv.put("pw",pw_enc);
								String totp=toStr(card_totp.getText());
								String totp_enc=crypt.enc(totp,KV("m_key"),KV("m_salt"),KV("m_iv"));
								cv.put("totp",totp_enc);
								String hint=toStr(card_hint.getText());
								String hint_enc=crypt.enc(hint,KV("m_key"),KV("m_salt"),KV("m_iv"));
								cv.put("hint",hint_enc);
								String rid=toStr(row.get("rowid"));
								if(DB.upd("pw",cv,"rowid=?",new String[]{rid})>-1){
									prevent_back=false;
									root.removeView(ol_card);
									re_draw();
								}else toast("Error");
								H.removeCallbacks(totp_run);
							});
						}};
						LinearLayout cardll=new LinearLayout(getContext()){{
							setId(ViewCompat.generateViewId());
							setOrientation(LinearLayout.VERTICAL);
							setPadding(32,32,32,32);
							setLayoutParams(new LinearLayout.LayoutParams(-1,-2){{
								setMargins(32,0,32,0);
							}});
							if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.JELLY_BEAN_MR1)
								setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
							pop_bg_radius(this);
							addView(new AppCompatTextView(getContext()){{ setTextColor(0xFF9E50BB);setText("Title:"); }});
							addView(card_title);
							addView(new AppCompatTextView(getContext()){{ setTextColor(0xFF9E50BB);setText("Password:"); }});
							addView(card_pw);
							addView(new AppCompatTextView(getContext()){{ setTextColor(0xFF9E50BB);setText("TOTP:"); }});
							addView(card_totp);
							if(Pattern.matches("[0-9A-Z]{8,}",totp_dec)){
								addView(totpll);
								H.post(totp_run);
							}
							addView(new AppCompatTextView(getContext()){{ setTextColor(0xFF9E50BB);setText("Hint:"); }});
							addView(card_hint);
							addView(new LinearLayout(getContext()){{ addView(btn_ok); }});
						}};
						ol_card.addView(cardll);
						center_it(ol_card,cardll);
						root.addView(ol_card);
						prevent_back=true;
					});
					setOnLongClickListener(v1->{
						alert(
							"Do you want to delete this Card?",
							(di,i)->{
								DB.exe("delete from pw where rowid="+toInt(row.get("rowid"))+";");
								re_draw();
							},
							(di,i)->{}
						);
						return false;
					});
					addView(new LinearLayout(getContext()){{// horizontal row
						addView(new AppCompatImageView(getContext()){{// icon
							int icon_size=(int)(44*getResources().getDisplayMetrics().density);
							setLayoutParams(new ViewGroup.LayoutParams(icon_size,icon_size));
							setImageResource(R.drawable.card);
						}});
						addView(new AppCompatTextView(getContext()){{// text
							setLayoutParams(new LinearLayout.LayoutParams(-1,-1){{
								setMargins(24,0,0,0);
							}});
							setTextSize(18);
							setTextColor(0xFFCFCFCF);
							setText(toStr(row.get("title")));
							setGravity(Gravity.CENTER_VERTICAL);
							if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.JELLY_BEAN_MR1)
								setTextDirection(TEXT_DIRECTION_LTR);
						}});
					}});
				}});
			}
		}
		if(have_any_record){
			cl1.addView(new View(start.this){{
				setLayoutParams(new LinearLayout.LayoutParams(-1,800));
			}});
			sv2.addView(cl1);
		}else toast("Empty !");

		HorizontalScrollView sv1=findViewById(R.id.sv1);
		sv1.removeAllViews();
		LinearLayout ll=new LinearLayout(start.this);
		ll.setOrientation(LinearLayout.HORIZONTAL);
		if(curr.equals("0")){
			ll.addView(top_path(new HashMap<String,String>(){{ put("id","0");put("title"," \uD83C\uDFE0 "); }}));
		}else{
			ArrayList<HashMap<String,String>> list=new ArrayList<>();
			if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.M){// android 6+
				list=DB.selrow("WITH RECURSIVE path AS (SELECT id,parent,title FROM cat WHERE id="+curr+" UNION ALL SELECT t.id,t.parent,t.title FROM cat t JOIN path a ON t.id=a.parent) SELECT id,title FROM path;");
				if(list.isEmpty())
					toast("CTE query fail @"+Build.VERSION.SDK_INT);
			}else{// old devices not supports SQLite CTE recursive query
				String current=curr;
				int recursive=32;
				while(!current.equals("0")){
					if(--recursive<0) break;
					HashMap<String,String> row=DB.se1row("SELECT id,parent,title FROM cat WHERE id="+current+";");
					if(!row.isEmpty()){
						current=row.get("parent");
						list.add(row);
					}
				}
			}
			Collections.reverse(list);
			if(!list.isEmpty()){
				ll.addView(top_path(new HashMap<String,String>(){{ put("id","0");put("title"," \uD83C\uDFE0 "); }}));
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
				re_draw();
			});
			if(toStr(row.get("id")).equals("0")){
				setOnLongClickListener(v1->{
					try{
						startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("tg://resolve?domain=cy"+"ru5x")));
					}catch(Exception ignored){}
					return false;
				});
			}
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
				setColor(0xFF303030);
				setCornerRadius(24f);
			}});
		}else{
			ViewCompat.setBackground(ll,new ColorDrawable(0xFF424242));
		}
	}

	public void flash_btn(AppCompatButton btn){
		Drawable bg=btn.getBackground();
		if(bg instanceof ColorDrawable){
			int old=((ColorDrawable)bg).getColor();
			H.postDelayed(()->{ btn.setBackgroundColor(old); },100);
			btn.setBackgroundColor(0xFFEFEFEF);
		}
	}

	public String totp(String str,int i){
		try{
			byte[] key=Base32.decode(str);
			byte[] data=ByteBuffer.allocate(8).putLong(i).array();
			HMac hmac=new HMac(new SHA1Digest());
			hmac.init(new KeyParameter(key));
			byte[] hash=new byte[hmac.getMacSize()];
			hmac.update(data,0,data.length);
			hmac.doFinal(hash,0);
			int offset=hash[hash.length-1] & 0xf;
			int binary=((hash[offset] & 0x7f)<<24) | ((hash[offset+1] & 0xff)<<16) | ((hash[offset+2] & 0xff)<<8) | (hash[offset+3] & 0xff);
			return String.format("%06d",binary%1000000);
		}catch(Exception e){ return ""; }
	}

}
