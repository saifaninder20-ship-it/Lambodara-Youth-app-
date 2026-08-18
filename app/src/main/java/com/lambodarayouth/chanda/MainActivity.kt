package com.lambodarayouth.chanda

import android.Manifest
import android.app.*
import android.os.*
import android.content.*
import android.graphics.Color
import android.net.Uri
import android.view.*
import android.webkit.WebView
import android.widget.*
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : Activity() {
    private lateinit var db: AppDb; private lateinit var printer: EscPosPrinter; private lateinit var root: LinearLayout; private var logoPick=false
    override fun onCreate(b: Bundle?) { super.onCreate(b); db=AppDb(this); printer=EscPosPrinter(this,db); requestPerms(); dashboard() }
    private fun requestPerms(){ if(Build.VERSION.SDK_INT>=31) requestPermissions(arrayOf(Manifest.permission.BLUETOOTH_CONNECT,Manifest.permission.BLUETOOTH_SCAN),5) }
    private fun screen(title:String){ root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL; setPadding(24,24,24,24)}; val sv=ScrollView(this); sv.addView(root); setContentView(sv); header(); TextView(this).also{it.text=title; it.textSize=22f; root.addView(it)} }
    private fun header(){ val s=db.settings(); val h=TextView(this); h.text="${s.title}\n${s.subtitle}"; h.textSize=24f; h.setTextColor(Color.rgb(245,124,0)); h.gravity=Gravity.CENTER; root.addView(h) }
    private fun btn(t:String, f:()->Unit)=Button(this).also{it.text=t; it.setOnClickListener{f()}; root.addView(it)}
    private fun input(h:String)=EditText(this).also{it.hint=h; root.addView(it)}
    private fun dashboard(filter:String="All"){ screen("Dashboard"); val all=db.records(); val rec=all.filter{it.status=="Received"}.sumOf{it.amount}; val pen=all.filter{it.status=="Pending"}.sumOf{it.amount}; root.addView(TextView(this).apply{text="Total: ₹%.2f\nReceived: ₹%.2f\nPending: ₹%.2f".format(all.sumOf{it.amount},rec,pen); textSize=18f}); btn("New Collection"){ form() }; btn("Admin Panel"){ login() }; val sp=Spinner(this); sp.adapter=ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listOf("All","Received","Pending")); root.addView(sp); btn("Apply Filter"){ dashboard(sp.selectedItem.toString()) }; db.records(filter).forEach{ r -> btn("#${r.receiptNo} ${r.donorName} ₹${r.amount} [${r.status}]"){ detail(r) } } }
    private fun form(){ screen("Add Collection"); val name=input("Donor Name"); val mob=input("Mobile Number"); val amt=input("Amount Paid"); val by=input("Received By"); val mode=Spinner(this); mode.adapter=ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listOf("Cash","UPI")); root.addView(mode); val status=Spinner(this); status.adapter=ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listOf("Received","Pending")); root.addView(status); btn("Save & Preview"){ val r=CollectionRecord(receiptNo="LY${System.currentTimeMillis().toString().takeLast(6)}", createdAt=System.currentTimeMillis(), donorName=name.text.toString(), mobile=mob.text.toString(), amount=amt.text.toString().toDoubleOrNull()?:0.0, paymentMode=mode.selectedItem.toString(), receivedBy=by.text.toString(), status=status.selectedItem.toString()); detail(r.copy(id=db.saveRecord(r))) }; btn("Back"){dashboard()} }
    private fun detail(r:CollectionRecord){ screen("Receipt"); val w=WebView(this); w.loadDataWithBaseURL(null, html(r), "text/html", "UTF-8", null); root.addView(w, LinearLayout.LayoutParams(-1,700)); btn("Print Receipt"){ pickPrinter(r) }; btn("Mark Received/Pending (App Only)"){ db.updateStatus(r.id, if(r.status=="Received")"Pending" else "Received"); dashboard() }; btn("Back"){dashboard()} }
    private fun html(r:CollectionRecord):String{ val s=db.settings(); val qr= if(r.paymentMode=="UPI" && s.upiQrUri!=null) "<p>Scan UPI QR</p><img width='180' src='${s.upiQrUri}'/>" else ""; val logo=s.logoUri ?: ""; return """<html><body style='text-align:center;font-family:sans-serif'><img width='120' src='$logo'/><h2>${s.title}</h2><b>${s.subtitle}</b><hr/><table style='width:100%;text-align:left'><tr><td>Receipt No</td><td>${r.receiptNo}</td></tr><tr><td>Date</td><td>${SimpleDateFormat("dd-MM-yyyy hh:mm a",Locale.US).format(Date(r.createdAt))}</td></tr><tr><td>Donor</td><td>${r.donorName}</td></tr><tr><td>Mobile</td><td>${r.mobile}</td></tr><tr><td>Amount</td><td>₹${"%.2f".format(r.amount)}</td></tr><tr><td>Payment</td><td>${r.paymentMode}</td></tr><tr><td>Received By</td><td>${r.receivedBy}</td></tr></table>$qr<hr/><b>${s.footer}</b></body></html>""" }
    private fun login(){ screen("Admin Login"); val u=input("User"); val p=input("Password"); p.inputType=0x00000081; btn("Login"){ if(u.text.toString()=="7936097176"&&p.text.toString()=="12112008") admin() else Toast.makeText(this,"Invalid login",0).show()}; btn("Back"){dashboard()} }
    private fun admin(){ screen("Admin Panel"); val s=db.settings(); val title=input("Header Title"); title.setText(s.title); val sub=input("Subtitle/Location"); sub.setText(s.subtitle); val foot=input("Receipt Footer"); foot.setText(s.footer); btn("Save Text"){ db.set("title",title.text.toString()); db.set("subtitle",sub.text.toString()); db.set("footer",foot.text.toString()); dashboard() }; btn("Change Header Logo"){ logoPick=true; pickImage() }; btn("Upload UPI QR Code"){ logoPick=false; pickImage() }; btn("Back"){dashboard()} }
    private fun pickImage(){ startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply{type="image/*"; addCategory(Intent.CATEGORY_OPENABLE); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)},9) }
    override fun onActivityResult(rq:Int, rc:Int, data:Intent?){ super.onActivityResult(rq,rc,data); if(rq==9&&rc==RESULT_OK){ val u:Uri=data?.data?:return; contentResolver.takePersistableUriPermission(u, Intent.FLAG_GRANT_READ_URI_PERMISSION); db.set(if(logoPick)"logoUri" else "upiQrUri", u.toString()); admin() } }
    private fun pickPrinter(r:CollectionRecord){ val devices=printer.pairedDevices().toList(); if(devices.isEmpty()) Toast.makeText(this,"Pair printer in Android Bluetooth settings first",1).show() else AlertDialog.Builder(this).setTitle("Select Printer").setItems(devices.map{it.name?:it.address}.toTypedArray()){_,i-> printer.print(r,devices[i]) }.show() }
}
