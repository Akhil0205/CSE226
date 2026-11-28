package com.example.ca4.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.ca4.model.Category
import com.example.ca4.model.Claim
import com.example.ca4.model.ClaimStatus
import com.example.ca4.model.ItemReport
import com.example.ca4.model.ItemStatus
import com.example.ca4.model.ItemType
import com.example.ca4.model.User
import com.example.ca4.model.UserRole
import java.util.UUID

class DatabaseHelper(val context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "campusfind.db"
        private const val DATABASE_VERSION = 2

        // Table Names
        private const val TABLE_USERS = "users"
        private const val TABLE_CATEGORIES = "categories"
        private const val TABLE_ITEMS = "item_reports"
        private const val TABLE_CLAIMS = "claims"
        private const val TABLE_MESSAGES = "chat_messages"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createUsersTable = """
            CREATE TABLE $TABLE_USERS (
                id TEXT PRIMARY KEY,
                username TEXT UNIQUE NOT NULL,
                email TEXT UNIQUE NOT NULL,
                fullName TEXT NOT NULL,
                role TEXT NOT NULL,
                phone TEXT,
                password TEXT NOT NULL
            )
        """.trimIndent()

        val createCategoriesTable = """
            CREATE TABLE $TABLE_CATEGORIES (
                id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                iconName TEXT NOT NULL
            )
        """.trimIndent()

        val createItemsTable = """
            CREATE TABLE $TABLE_ITEMS (
                id TEXT PRIMARY KEY,
                title TEXT NOT NULL,
                description TEXT NOT NULL,
                itemType TEXT NOT NULL,
                categoryId TEXT NOT NULL,
                categoryName TEXT NOT NULL,
                location TEXT NOT NULL,
                dateString TEXT NOT NULL,
                status TEXT NOT NULL,
                createdByUserId TEXT NOT NULL,
                createdByUsername TEXT NOT NULL,
                contactInfo TEXT NOT NULL,
                imageUrl TEXT,
                createdAtTimestamp INTEGER NOT NULL
            )
        """.trimIndent()

        val createClaimsTable = """
            CREATE TABLE $TABLE_CLAIMS (
                id TEXT PRIMARY KEY,
                itemId TEXT NOT NULL,
                itemTitle TEXT NOT NULL,
                claimantUserId TEXT NOT NULL,
                claimantUsername TEXT NOT NULL,
                claimantContact TEXT NOT NULL,
                message TEXT NOT NULL,
                status TEXT NOT NULL,
                createdAtTimestamp INTEGER NOT NULL,
                reviewedAtTimestamp INTEGER
            )
        """.trimIndent()

        val createMessagesTable = """
            CREATE TABLE $TABLE_MESSAGES (
                id TEXT PRIMARY KEY,
                itemId TEXT NOT NULL,
                claimId TEXT NOT NULL,
                senderUserId TEXT NOT NULL,
                senderUsername TEXT NOT NULL,
                message TEXT NOT NULL,
                createdAtTimestamp INTEGER NOT NULL
            )
        """.trimIndent()

        db.execSQL(createUsersTable)
        db.execSQL(createCategoriesTable)
        db.execSQL(createItemsTable)
        db.execSQL(createClaimsTable)
        db.execSQL(createMessagesTable)

        seedInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_MESSAGES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CLAIMS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ITEMS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CATEGORIES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    private fun seedInitialData(db: SQLiteDatabase) {
        // Seed Default Users
        val adminUser = ContentValues().apply {
            put("id", "user_admin")
            put("username", "admin")
            put("email", "admin@campus.edu")
            put("fullName", "Campus Admin")
            put("role", UserRole.ADMIN.name)
            put("phone", "+1 555-0199")
            put("password", "admin123")
        }
        val studentUser = ContentValues().apply {
            put("id", "user_student1")
            put("username", "aashirwad")
            put("email", "aashirwad@campus.edu")
            put("fullName", "Aashirwad Singh")
            put("role", UserRole.STUDENT.name)
            put("phone", "+1 555-0142")
            put("password", "student123")
        }
        val studentUser2 = ContentValues().apply {
            put("id", "user_student2")
            put("username", "priya_m")
            put("email", "priya@campus.edu")
            put("fullName", "Priya Sharma")
            put("role", UserRole.STUDENT.name)
            put("phone", "+1 555-0178")
            put("password", "password123")
        }
        db.insert(TABLE_USERS, null, adminUser)
        db.insert(TABLE_USERS, null, studentUser)
        db.insert(TABLE_USERS, null, studentUser2)

        // Seed Categories
        val categories = listOf(
            Category("cat_1", "Electronics", "Devices"),
            Category("cat_2", "Books & Notes", "Book"),
            Category("cat_3", "Keys & Cards", "Key"),
            Category("cat_4", "Bags & Wallets", "ShoppingBag"),
            Category("cat_5", "Clothing & Accessories", "Checkroom"),
            Category("cat_6", "Sports & Fitness", "FitnessCenter"),
            Category("cat_7", "Other Belongings", "MoreHoriz")
        )

        for (cat in categories) {
            val cv = ContentValues().apply {
                put("id", cat.id)
                put("name", cat.name)
                put("iconName", cat.iconName)
            }
            db.insert(TABLE_CATEGORIES, null, cv)
        }

        // Seed Initial Items
        val item1 = ContentValues().apply {
            put("id", "item_1")
            put("title", "Blue HP Laptop Bag")
            put("description", "Found a blue HP backpack containing a notebook and charger on table #4 in Central Library.")
            put("itemType", ItemType.FOUND.name)
            put("categoryId", "cat_4")
            put("categoryName", "Bags & Wallets")
            put("location", "Central Library - 2nd Floor")
            put("dateString", "2026-11-15")
            put("status", ItemStatus.ACTIVE.name)
            put("createdByUserId", "user_admin")
            put("createdByUsername", "admin")
            put("contactInfo", "admin@campus.edu / Library Helpdesk")
            putNull("imageUrl")
            put("createdAtTimestamp", System.currentTimeMillis() - 86400000 * 3)
        }

        val item2 = ContentValues().apply {
            put("id", "item_2")
            put("title", "Lost iPhone 14 Pro Max")
            put("description", "Lost my space black iPhone with a clear phone case near Block C Cafeteria around 2:00 PM.")
            put("itemType", ItemType.LOST.name)
            put("categoryId", "cat_1")
            put("categoryName", "Electronics")
            put("location", "Block C Cafeteria")
            put("dateString", "2026-11-16")
            put("status", ItemStatus.ACTIVE.name)
            put("createdByUserId", "user_student1")
            put("createdByUsername", "aashirwad")
            put("contactInfo", "aashirwad@campus.edu / +1 555-0142")
            putNull("imageUrl")
            put("createdAtTimestamp", System.currentTimeMillis() - 86400000 * 2)
        }

        val item3 = ContentValues().apply {
            put("id", "item_3")
            put("title", "Keychain with 3 Silver Keys")
            put("description", "Found a silver keychain with a red leather fob near the Football Ground bleachers.")
            put("itemType", ItemType.FOUND.name)
            put("categoryId", "cat_3")
            put("categoryName", "Keys & Cards")
            put("location", "Sports Complex / Football Ground")
            put("dateString", "2026-11-17")
            put("status", ItemStatus.ACTIVE.name)
            put("createdByUserId", "user_student2")
            put("createdByUsername", "priya_m")
            put("contactInfo", "priya@campus.edu")
            putNull("imageUrl")
            put("createdAtTimestamp", System.currentTimeMillis() - 86400000 * 1)
        }

        db.insert(TABLE_ITEMS, null, item1)
        db.insert(TABLE_ITEMS, null, item2)
        db.insert(TABLE_ITEMS, null, item3)

        // Seed Initial Claim
        val claim1 = ContentValues().apply {
            put("id", "claim_1")
            put("itemId", "item_1")
            put("itemTitle", "Blue HP Laptop Bag")
            put("claimantUserId", "user_student1")
            put("claimantUsername", "aashirwad")
            put("claimantContact", "aashirwad@campus.edu")
            put("message", "This is my laptop bag! It has my OS lecture notes inside with my name on the cover page.")
            put("status", ClaimStatus.PENDING.name)
            put("createdAtTimestamp", System.currentTimeMillis() - 3600000 * 4)
            putNull("reviewedAtTimestamp")
        }
        db.insert(TABLE_CLAIMS, null, claim1)
    }

    // --- CRUD Queries ---
    fun getAllUsers(): List<User> {
        val list = mutableListOf<User>()
        val db = readableDatabase
        val cursor = db.query(TABLE_USERS, null, null, null, null, null, "fullName ASC")
        while (cursor.moveToNext()) {
            list.add(
                User(
                    id = cursor.getString(cursor.getColumnIndexOrThrow("id")),
                    username = cursor.getString(cursor.getColumnIndexOrThrow("username")),
                    email = cursor.getString(cursor.getColumnIndexOrThrow("email")),
                    fullName = cursor.getString(cursor.getColumnIndexOrThrow("fullName")),
                    role = try { UserRole.valueOf(cursor.getString(cursor.getColumnIndexOrThrow("role"))) } catch (e: Exception) { UserRole.STUDENT },
                    phone = cursor.getString(cursor.getColumnIndexOrThrow("phone")) ?: ""
                )
            )
        }
        cursor.close()
        return list
    }

    fun authenticateUser(credential: String, pass: String): User? {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_USERS WHERE (username = ? OR email = ?) AND password = ?",
            arrayOf(credential, credential, pass)
        )
        var user: User? = null
        if (cursor.moveToFirst()) {
            user = User(
                id = cursor.getString(cursor.getColumnIndexOrThrow("id")),
                username = cursor.getString(cursor.getColumnIndexOrThrow("username")),
                email = cursor.getString(cursor.getColumnIndexOrThrow("email")),
                fullName = cursor.getString(cursor.getColumnIndexOrThrow("fullName")),
                role = try { UserRole.valueOf(cursor.getString(cursor.getColumnIndexOrThrow("role"))) } catch (e: Exception) { UserRole.STUDENT },
                phone = cursor.getString(cursor.getColumnIndexOrThrow("phone")) ?: ""
            )
        }
        cursor.close()
        return user
    }

    fun createUser(user: User, pass: String): Boolean {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put("id", user.id)
            put("username", user.username)
            put("email", user.email)
            put("fullName", user.fullName)
            put("role", user.role.name)
            put("phone", user.phone)
            put("password", pass)
        }
        val result = db.insert(TABLE_USERS, null, cv)
        return result != -1L
    }

    // --- Category Operations ---
    fun getAllCategories(): List<Category> {
        val list = mutableListOf<Category>()
        val db = readableDatabase
        val cursor = db.query(TABLE_CATEGORIES, null, null, null, null, null, "name ASC")
        while (cursor.moveToNext()) {
            list.add(
                Category(
                    id = cursor.getString(cursor.getColumnIndexOrThrow("id")),
                    name = cursor.getString(cursor.getColumnIndexOrThrow("name")),
                    iconName = cursor.getString(cursor.getColumnIndexOrThrow("iconName"))
                )
            )
        }
        cursor.close()
        return list
    }

    fun addCategory(category: Category): Boolean {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put("id", category.id)
            put("name", category.name)
            put("iconName", category.iconName)
        }
        return db.insert(TABLE_CATEGORIES, null, cv) != -1L
    }

    fun deleteCategory(id: String): Boolean {
        val db = writableDatabase
        return db.delete(TABLE_CATEGORIES, "id = ?", arrayOf(id)) > 0
    }

    // --- Item Reports Operations ---
    fun getAllItemReports(): List<ItemReport> {
        val list = mutableListOf<ItemReport>()
        val db = readableDatabase
        val cursor = db.query(TABLE_ITEMS, null, null, null, null, null, "createdAtTimestamp DESC")
        while (cursor.moveToNext()) {
            list.add(
                ItemReport(
                    id = cursor.getString(cursor.getColumnIndexOrThrow("id")),
                    title = cursor.getString(cursor.getColumnIndexOrThrow("title")),
                    description = cursor.getString(cursor.getColumnIndexOrThrow("description")),
                    itemType = try { ItemType.valueOf(cursor.getString(cursor.getColumnIndexOrThrow("itemType"))) } catch (e: Exception) { ItemType.LOST },
                    categoryId = cursor.getString(cursor.getColumnIndexOrThrow("categoryId")),
                    categoryName = cursor.getString(cursor.getColumnIndexOrThrow("categoryName")),
                    location = cursor.getString(cursor.getColumnIndexOrThrow("location")),
                    dateString = cursor.getString(cursor.getColumnIndexOrThrow("dateString")),
                    status = try { ItemStatus.valueOf(cursor.getString(cursor.getColumnIndexOrThrow("status"))) } catch (e: Exception) { ItemStatus.ACTIVE },
                    createdByUserId = cursor.getString(cursor.getColumnIndexOrThrow("createdByUserId")),
                    createdByUsername = cursor.getString(cursor.getColumnIndexOrThrow("createdByUsername")),
                    contactInfo = cursor.getString(cursor.getColumnIndexOrThrow("contactInfo")),
                    imageUrl = cursor.getString(cursor.getColumnIndexOrThrow("imageUrl")),
                    createdAtTimestamp = cursor.getLong(cursor.getColumnIndexOrThrow("createdAtTimestamp"))
                )
            )
        }
        cursor.close()
        return list
    }

    fun insertItemReport(item: ItemReport): Boolean {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put("id", item.id)
            put("title", item.title)
            put("description", item.description)
            put("itemType", item.itemType.name)
            put("categoryId", item.categoryId)
            put("categoryName", item.categoryName)
            put("location", item.location)
            put("dateString", item.dateString)
            put("status", item.status.name)
            put("createdByUserId", item.createdByUserId)
            put("createdByUsername", item.createdByUsername)
            put("contactInfo", item.contactInfo)
            put("imageUrl", item.imageUrl)
            put("createdAtTimestamp", item.createdAtTimestamp)
        }
        return db.insert(TABLE_ITEMS, null, cv) != -1L
    }

    fun updateItemStatus(itemId: String, newStatus: ItemStatus): Boolean {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put("status", newStatus.name)
        }
        return db.update(TABLE_ITEMS, cv, "id = ?", arrayOf(itemId)) > 0
    }

    fun deleteItemReport(itemId: String): Boolean {
        val db = writableDatabase
        db.delete(TABLE_CLAIMS, "itemId = ?", arrayOf(itemId))
        return db.delete(TABLE_ITEMS, "id = ?", arrayOf(itemId)) > 0
    }

    // --- Claims Operations ---
    fun getAllClaims(): List<Claim> {
        val list = mutableListOf<Claim>()
        val db = readableDatabase
        val cursor = db.query(TABLE_CLAIMS, null, null, null, null, null, "createdAtTimestamp DESC")
        while (cursor.moveToNext()) {
            val reviewedAt = if (cursor.isNull(cursor.getColumnIndexOrThrow("reviewedAtTimestamp"))) null else cursor.getLong(cursor.getColumnIndexOrThrow("reviewedAtTimestamp"))
            list.add(
                Claim(
                    id = cursor.getString(cursor.getColumnIndexOrThrow("id")),
                    itemId = cursor.getString(cursor.getColumnIndexOrThrow("itemId")),
                    itemTitle = cursor.getString(cursor.getColumnIndexOrThrow("itemTitle")),
                    claimantUserId = cursor.getString(cursor.getColumnIndexOrThrow("claimantUserId")),
                    claimantUsername = cursor.getString(cursor.getColumnIndexOrThrow("claimantUsername")),
                    claimantContact = cursor.getString(cursor.getColumnIndexOrThrow("claimantContact")),
                    message = cursor.getString(cursor.getColumnIndexOrThrow("message")),
                    status = try { ClaimStatus.valueOf(cursor.getString(cursor.getColumnIndexOrThrow("status"))) } catch (e: Exception) { ClaimStatus.PENDING },
                    createdAtTimestamp = cursor.getLong(cursor.getColumnIndexOrThrow("createdAtTimestamp")),
                    reviewedAtTimestamp = reviewedAt
                )
            )
        }
        cursor.close()
        return list
    }

    fun insertClaim(claim: Claim): Boolean {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put("id", claim.id)
            put("itemId", claim.itemId)
            put("itemTitle", claim.itemTitle)
            put("claimantUserId", claim.claimantUserId)
            put("claimantUsername", claim.claimantUsername)
            put("claimantContact", claim.claimantContact)
            put("message", claim.message)
            put("status", claim.status.name)
            put("createdAtTimestamp", claim.createdAtTimestamp)
            put("reviewedAtTimestamp", claim.reviewedAtTimestamp)
        }
        return db.insert(TABLE_CLAIMS, null, cv) != -1L
    }

    fun updateClaimStatus(claimId: String, status: ClaimStatus): Boolean {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put("status", status.name)
            put("reviewedAtTimestamp", System.currentTimeMillis())
        }
        return db.update(TABLE_CLAIMS, cv, "id = ?", arrayOf(claimId)) > 0
    }

    private fun ensureMessagesTable(db: SQLiteDatabase) {
        val createMessagesTable = """
            CREATE TABLE IF NOT EXISTS $TABLE_MESSAGES (
                id TEXT PRIMARY KEY,
                itemId TEXT NOT NULL,
                claimId TEXT NOT NULL,
                senderUserId TEXT NOT NULL,
                senderUsername TEXT NOT NULL,
                message TEXT NOT NULL,
                createdAtTimestamp INTEGER NOT NULL
            )
        """.trimIndent()
        db.execSQL(createMessagesTable)
    }

    // --- Chat Messages Operations ---
    fun getChatMessagesForClaim(claimId: String): List<com.example.ca4.model.ChatMessage> {
        val list = mutableListOf<com.example.ca4.model.ChatMessage>()
        val db = writableDatabase
        ensureMessagesTable(db)
        try {
            val cursor = db.query(TABLE_MESSAGES, null, "claimId = ?", arrayOf(claimId), null, null, "createdAtTimestamp ASC")
            while (cursor.moveToNext()) {
                list.add(
                    com.example.ca4.model.ChatMessage(
                        id = cursor.getString(cursor.getColumnIndexOrThrow("id")),
                        itemId = cursor.getString(cursor.getColumnIndexOrThrow("itemId")),
                        claimId = cursor.getString(cursor.getColumnIndexOrThrow("claimId")),
                        senderUserId = cursor.getString(cursor.getColumnIndexOrThrow("senderUserId")),
                        senderUsername = cursor.getString(cursor.getColumnIndexOrThrow("senderUsername")),
                        message = cursor.getString(cursor.getColumnIndexOrThrow("message")),
                        createdAtTimestamp = cursor.getLong(cursor.getColumnIndexOrThrow("createdAtTimestamp"))
                    )
                )
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun insertChatMessage(msg: com.example.ca4.model.ChatMessage): Boolean {
        val db = writableDatabase
        ensureMessagesTable(db)
        val cv = ContentValues().apply {
            put("id", msg.id)
            put("itemId", msg.itemId)
            put("claimId", msg.claimId)
            put("senderUserId", msg.senderUserId)
            put("senderUsername", msg.senderUsername)
            put("message", msg.message)
            put("createdAtTimestamp", msg.createdAtTimestamp)
        }
        return db.insert(TABLE_MESSAGES, null, cv) != -1L
    }
}
