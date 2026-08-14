package com.lambodarayouth.chanda

import android.content.*
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class AppDb(context: Context) : SQLiteOpenHelper(context, "lambodara_youth.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""CREATE TABLE collections(id INTEGER PRIMARY KEY AUTOINCREMENT, receiptNo TEXT, createdAt INTEGER, donorName TEXT, mobile TEXT, amount REAL, paymentMode TEXT, receivedBy TEXT, status TEXT)""")
        db.execSQL("""CREATE TABLE settings(k TEXT PRIMARY KEY, v TEXT)""")
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
    fun saveRecord(r: CollectionRecord): Long {
        val cv = ContentValues().apply { put("receiptNo", r.receiptNo); put("createdAt", r.createdAt); put("donorName", r.donorName); put("mobile", r.mobile); put("amount", r.amount); put("paymentMode", r.paymentMode); put("receivedBy", r.receivedBy); put("status", r.status) }
        return writableDatabase.insert("collections", null, cv)
    }
    fun updateStatus(id: Long, status: String) { writableDatabase.execSQL("UPDATE collections SET status=? WHERE id=?", arrayOf(status, id)) }
    fun records(filter: String? = null): List<CollectionRecord> {
        val args = if (filter == null || filter == "All") emptyArray() else arrayOf(filter)
        val where = if (args.isEmpty()) "" else "WHERE status=?"
        val c = readableDatabase.rawQuery("SELECT * FROM collections $where ORDER BY id DESC", args)
        val out = mutableListOf<CollectionRecord>()
        c.use { while (it.moveToNext()) out += CollectionRecord(it.getLong(0), it.getString(1), it.getLong(2), it.getString(3), it.getString(4), it.getDouble(5), it.getString(6), it.getString(7), it.getString(8)) }
        return out
    }
    fun set(k: String, v: String?) { if (v == null) writableDatabase.delete("settings", "k=?", arrayOf(k)) else writableDatabase.replace("settings", null, ContentValues().apply { put("k", k); put("v", v) }) }
    fun get(k: String): String? = readableDatabase.rawQuery("SELECT v FROM settings WHERE k=?", arrayOf(k)).use { if (it.moveToFirst()) it.getString(0) else null }
    fun settings() = AppSettings(get("title") ?: "LAMBODARA YOUTH", get("subtitle") ?: "KOTHIRAMPUR, KARIMNAGAR", get("footer") ?: "| Jay Ganesh", get("logoUri"), get("upiQrUri"), get("printerAddress"), get("paperWidth")?.toIntOrNull() ?: 58)
}
