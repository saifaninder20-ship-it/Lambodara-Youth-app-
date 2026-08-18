package com.lambodarayouth.chanda

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.*
import android.net.Uri
import android.os.Build
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.*

class EscPosPrinter(private val context: Context, private val db: AppDb) {
    private val spp = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    fun pairedDevices(): Set<BluetoothDevice> = if (hasBtPermission()) BluetoothAdapter.getDefaultAdapter()?.bondedDevices ?: emptySet() else emptySet()
    fun print(record: CollectionRecord, device: BluetoothDevice) {
        if (!hasBtPermission()) error("Bluetooth permission is required")
        val socket = device.createRfcommSocketToServiceRecord(spp)
        socket.connect(); socket.outputStream.use { it.write(buildReceipt(record)); it.flush() }; socket.close()
        db.set("printerAddress", device.address)
    }
    fun autoPrint(record: CollectionRecord) {
        val addr = db.settings().printerAddress ?: error("Select printer first")
        val dev = pairedDevices().firstOrNull { it.address == addr } ?: error("Saved printer not paired")
        print(record, dev)
    }
    private fun buildReceipt(r: CollectionRecord): ByteArray {
        val s = db.settings(); val out = ByteArrayOutputStream(); fun w(vararg b: Int)=out.write(byteArrayOf(*b.map{it.toByte()}.toByteArray()))
        w(0x1B,0x40); bitmap(s.logoUri, 160)?.let { out.write(raster(it)); w(0x0A) }
        center(out); bold(out,true); size(out,1); text(out, "${s.title}, ${s.subtitle}\n"); size(out,0); bold(out,false); line(out)
        left(out); text(out, "Receipt No : ${r.receiptNo}\nDate & Time: ${SimpleDateFormat("dd-MM-yyyy hh:mm a", Locale.US).format(Date(r.createdAt))}\nDonor Name : ${r.donorName}\nMobile No. : ${r.mobile}\nAmount Paid: Rs. %.2f\nPayment    : ${r.paymentMode}\nReceived By: ${r.receivedBy}\n".format(r.amount))
        if (r.paymentMode == "UPI") { line(out); center(out); text(out, "Scan UPI QR\n"); bitmap(s.upiQrUri, 220)?.let { out.write(raster(it)); w(0x0A) } }
        line(out); center(out); bold(out,true); text(out, "${s.footer}\n\n\n"); bold(out,false); w(0x1D,0x56,0x41,0x10); return out.toByteArray()
    }
    private fun bitmap(uri: String?, width: Int): Bitmap? = try { val src = if (uri == null) defaultLogo(width) else BitmapFactory.decodeStream(context.contentResolver.openInputStream(Uri.parse(uri))); val h = (src.height * (width.toFloat()/src.width)).toInt(); mono(Bitmap.createScaledBitmap(src, width, h, true)) } catch (_: Exception) { defaultLogo(width) }
    private fun defaultLogo(w: Int): Bitmap { val b=Bitmap.createBitmap(w,w,Bitmap.Config.ARGB_8888); val c=Canvas(b); val p=Paint(1); p.color=Color.WHITE; c.drawRect(0f,0f,w.toFloat(),w.toFloat(),p); p.color=Color.BLACK; p.style=Paint.Style.STROKE; p.strokeWidth=4f; c.drawCircle(w/2f,w/2f,w/2f-6,p); p.style=Paint.Style.FILL; p.textAlign=Paint.Align.CENTER; p.textSize=w/7f; c.drawText("ॐ",w/2f,w/2f,p); p.textSize=w/12f; c.drawText("LAMBODARA",w/2f,w*0.72f,p); return b }
    private fun mono(src: Bitmap): Bitmap { val b=Bitmap.createBitmap(src.width,src.height,Bitmap.Config.ARGB_8888); for(x in 0 until src.width) for(y in 0 until src.height){ val p=src.getPixel(x,y); val g=(Color.red(p)+Color.green(p)+Color.blue(p))/3; b.setPixel(x,y, if(g<150) Color.BLACK else Color.WHITE)}; return b }
    private fun raster(b: Bitmap): ByteArray { val bytes=ByteArrayOutputStream(); val widthBytes=(b.width+7)/8; bytes.write(byteArrayOf(0x1D,0x76,0x30,0x00,widthBytes.toByte(),0,(b.height and 255).toByte(),((b.height shr 8) and 255).toByte())); for(y in 0 until b.height) for(xb in 0 until widthBytes){ var v=0; for(bit in 0..7){ val x=xb*8+bit; if(x<b.width && b.getPixel(x,y)==Color.BLACK) v = v or (0x80 shr bit)}; bytes.write(v)}; return bytes.toByteArray() }
    private fun text(o: ByteArrayOutputStream, t: String)=o.write(t.toByteArray(Charsets.UTF_8)); private fun center(o:ByteArrayOutputStream)=o.write(byteArrayOf(0x1B,0x61,1)); private fun left(o:ByteArrayOutputStream)=o.write(byteArrayOf(0x1B,0x61,0)); private fun bold(o:ByteArrayOutputStream,on:Boolean)=o.write(byteArrayOf(0x1B,0x45, if(on)1 else 0)); private fun size(o:ByteArrayOutputStream,n:Int)=o.write(byteArrayOf(0x1D,0x21,n.toByte())); private fun line(o:ByteArrayOutputStream)=text(o,"--------------------------------\n")
    private fun hasBtPermission() = Build.VERSION.SDK_INT < 31 || context.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
}
