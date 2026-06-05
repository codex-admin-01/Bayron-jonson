package com.example.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf

enum class AppLanguage(val code: String, val displayName: String) {
    ENGLISH("en", "English"),
    BANGLA("bn", "বাংলা")
}

object Translation {
    private val texts = mapOf(
        "app_title" to mapOf(AppLanguage.ENGLISH to "HisabKitab BD", AppLanguage.BANGLA to "হিসাবকিতাব বিডি"),
        "total_balance" to mapOf(AppLanguage.ENGLISH to "Total Balance", AppLanguage.BANGLA to "মোট ব্যালেন্স"),
        "monthly_income" to mapOf(AppLanguage.ENGLISH to "Monthly Income", AppLanguage.BANGLA to "মাসিক আয়"),
        "monthly_expense" to mapOf(AppLanguage.ENGLISH to "Monthly Expense", AppLanguage.BANGLA to "মাসিক ব্যয়"),
        "recent_transactions" to mapOf(AppLanguage.ENGLISH to "Recent Transactions", AppLanguage.BANGLA to "সাম্প্রতিক লেনদেন"),
        "analytics" to mapOf(AppLanguage.ENGLISH to "Analytics", AppLanguage.BANGLA to "বিশ্লেষণ"),
        "wallets" to mapOf(AppLanguage.ENGLISH to "Wallets", AppLanguage.BANGLA to "ওয়ালেট সমূহ"),
        "settings" to mapOf(AppLanguage.ENGLISH to "Settings", AppLanguage.BANGLA to "সেটিংস"),
        "home" to mapOf(AppLanguage.ENGLISH to "Home", AppLanguage.BANGLA to "হোম"),
        "add_transaction" to mapOf(AppLanguage.ENGLISH to "Add Transaction", AppLanguage.BANGLA to "লেনদেন যোগ করুন"),
        "edit_transaction" to mapOf(AppLanguage.ENGLISH to "Edit Transaction", AppLanguage.BANGLA to "লেনদেন সংশোধন"),
        "income" to mapOf(AppLanguage.ENGLISH to "Income", AppLanguage.BANGLA to "আয়"),
        "expense" to mapOf(AppLanguage.ENGLISH to "Expense", AppLanguage.BANGLA to "ব্যয়"),
        "amount" to mapOf(AppLanguage.ENGLISH to "Amount", AppLanguage.BANGLA to "পরিমাণ"),
        "category" to mapOf(AppLanguage.ENGLISH to "Category", AppLanguage.BANGLA to "ক্যাটাগরি"),
        "wallet" to mapOf(AppLanguage.ENGLISH to "Wallet", AppLanguage.BANGLA to "ওয়ালেট"),
        "note" to mapOf(AppLanguage.ENGLISH to "Note (Optional)", AppLanguage.BANGLA to "নোট (ঐচ্ছিক)"),
        "date" to mapOf(AppLanguage.ENGLISH to "Date", AppLanguage.BANGLA to "তারিখ"),
        "cancel" to mapOf(AppLanguage.ENGLISH to "Cancel", AppLanguage.BANGLA to "বাতিল"),
        "save" to mapOf(AppLanguage.ENGLISH to "Save", AppLanguage.BANGLA to "সংরক্ষণ"),
        "delete" to mapOf(AppLanguage.ENGLISH to "Delete", AppLanguage.BANGLA to "মুছে ফেলুন"),
        "search" to mapOf(AppLanguage.ENGLISH to "Search transactions...", AppLanguage.BANGLA to "লেনদেন খুঁজুন..."),
        "filter_by_category" to mapOf(AppLanguage.ENGLISH to "Filter by Category", AppLanguage.BANGLA to "ক্যাটাগরি ফিল্টার"),
        "filter_by_wallet" to mapOf(AppLanguage.ENGLISH to "Filter by Wallet", AppLanguage.BANGLA to "ওয়ালেট ফিল্টার"),
        "all" to mapOf(AppLanguage.ENGLISH to "All", AppLanguage.BANGLA to "সবগুলো"),
        "budget_limit" to mapOf(AppLanguage.ENGLISH to "Monthly Budget Limit", AppLanguage.BANGLA to "মাসিক বাজেট সীমা"),
        "budget_warning" to mapOf(AppLanguage.ENGLISH to "Warning: Budget Exceeded!", AppLanguage.BANGLA to "সতর্কতা: বাজেট অতিক্রম!"),
        "budget_warning_desc" to mapOf(
            AppLanguage.ENGLISH to "You have spent %s which is more than your limit %s.",
            AppLanguage.BANGLA to "আপনি %s ব্যয় করেছেন যা আপনার নির্ধারিত সীমা %s এর চেয়ে বেশি।"
        ),
        "language" to mapOf(AppLanguage.ENGLISH to "App Language", AppLanguage.BANGLA to "অ্যাপের ভাষা"),
        "currency" to mapOf(AppLanguage.ENGLISH to "Currency Settings", AppLanguage.BANGLA to "কারেন্সি সেটিংস"),
        "backup_restore" to mapOf(AppLanguage.ENGLISH to "Backup & Restore", AppLanguage.BANGLA to "ব্যাকআপ এবং রিস্টোর"),
        "export_pdf" to mapOf(AppLanguage.ENGLISH to "Export as PDF Report", AppLanguage.BANGLA to "PDF রিপোর্ট এক্সপোর্ট"),
        "export_excel" to mapOf(AppLanguage.ENGLISH to "Export as Excel (CSV)", AppLanguage.BANGLA to "Excel (CSV) এক্সপোর্ট"),
        "dark_mode" to mapOf(AppLanguage.ENGLISH to "Dark Mode", AppLanguage.BANGLA to "ডার্ক মোড"),
        "pin_lock" to mapOf(AppLanguage.ENGLISH to "PIN Lock Security", AppLanguage.BANGLA to "পিন লক সিকিউরিটি"),
        "set_pin" to mapOf(AppLanguage.ENGLISH to "Set PIN Code (4 Digits)", AppLanguage.BANGLA to "পিন কোড সেট করুন (৪ সংখ্যা)"),
        "enter_pin" to mapOf(AppLanguage.ENGLISH to "Enter PIN to Access", AppLanguage.BANGLA to "প্রবেশ করতে পিন দিন"),
        "wrong_pin" to mapOf(AppLanguage.ENGLISH to "Invalid PIN! Try again.", AppLanguage.BANGLA to "ভুল পিন! আবার চেষ্টা করুন।"),
        "export_success" to mapOf(AppLanguage.ENGLISH to "Exported successfully!", AppLanguage.BANGLA to "সফলভাবে এক্সপোর্ট করা হয়েছে!"),
        "backup_copied" to mapOf(AppLanguage.ENGLISH to "Backup JSON copied to clipboard!", AppLanguage.BANGLA to "ব্যাকআপ JSON ক্লিপবোর্ডে কপি হয়েছে!"),
        "restore_success" to mapOf(AppLanguage.ENGLISH to "Data restored successfully!", AppLanguage.BANGLA to "তথ্য সফলভাবে রিস্টোর হয়েছে!"),
        "restore_error" to mapOf(AppLanguage.ENGLISH to "Failed to restore backup!", AppLanguage.BANGLA to "ব্যাকআপ রিস্টোর ব্যর্থ হয়েছে!"),
        "no_transactions" to mapOf(AppLanguage.ENGLISH to "No transactions found", AppLanguage.BANGLA to "কোনো লেনদেন পাওয়া যায়নি"),
        "pie_chart_title" to mapOf(AppLanguage.ENGLISH to "Expense breakdown", AppLanguage.BANGLA to "ব্যয়ের অনুপাত"),
        "cash" to mapOf(AppLanguage.ENGLISH to "Cash", AppLanguage.BANGLA to "ক্যাশ"),
        "bkash" to mapOf(AppLanguage.ENGLISH to "bKash", AppLanguage.BANGLA to "বিকাশ"),
        "nagad" to mapOf(AppLanguage.ENGLISH to "Nagad", AppLanguage.BANGLA to "নগদ"),
        "bank" to mapOf(AppLanguage.ENGLISH to "Bank", AppLanguage.BANGLA to "ব্যাংক"),
        "import_dummy" to mapOf(AppLanguage.ENGLISH to "Import Dummy Data", AppLanguage.BANGLA to "ডামি ডাটা লোড করুন"),
        "dummy_loaded" to mapOf(AppLanguage.ENGLISH to "Dummy transactions populated!", AppLanguage.BANGLA to "নমুনা লেনদেন সফলভাবে যোগ হয়েছে!"),
        "note_hint" to mapOf(AppLanguage.ENGLISH to "Grocery, tuition, salary...", AppLanguage.BANGLA to "বাজার খরচ, বেতন, টিউশনি..."),
        "select_category" to mapOf(AppLanguage.ENGLISH to "Select Category", AppLanguage.BANGLA to "ক্যাটাগরি নির্বাচন করুন"),
        "select_wallet" to mapOf(AppLanguage.ENGLISH to "Select Wallet", AppLanguage.BANGLA to "ওয়ালেট নির্বাচন করুন"),
        "food" to mapOf(AppLanguage.ENGLISH to "Food", AppLanguage.BANGLA to "খাবার"),
        "transport" to mapOf(AppLanguage.ENGLISH to "Transport", AppLanguage.BANGLA to "যাতায়াত"),
        "shopping" to mapOf(AppLanguage.ENGLISH to "Shopping", AppLanguage.BANGLA to "কেনাকাটা"),
        "education" to mapOf(AppLanguage.ENGLISH to "Education", AppLanguage.BANGLA to "শিক্ষা"),
        "internet" to mapOf(AppLanguage.ENGLISH to "Internet", AppLanguage.BANGLA to "ইন্টারনেট"),
        "medicine" to mapOf(AppLanguage.ENGLISH to "Medicine", AppLanguage.BANGLA to "ওষুধ"),
        "family" to mapOf(AppLanguage.ENGLISH to "Family", AppLanguage.BANGLA to "পরিবার"),
        "savings" to mapOf(AppLanguage.ENGLISH to "Savings", AppLanguage.BANGLA to "সঞ্চয়"),
        "others" to mapOf(AppLanguage.ENGLISH to "Others", AppLanguage.BANGLA to "অন্যান্য"),
        "currency_bdt" to mapOf(AppLanguage.ENGLISH to "BDT (৳)", AppLanguage.BANGLA to "টাকা (৳)"),
        "currency_usd" to mapOf(AppLanguage.ENGLISH to "USD ($)", AppLanguage.BANGLA to "ডলার ($)"),
        "pin_enabled" to mapOf(AppLanguage.ENGLISH to "PIN lock is active.", AppLanguage.BANGLA to "পিন লক চালু আছে।"),
        "pin_disabled" to mapOf(AppLanguage.ENGLISH to "PIN lock is inactive.", AppLanguage.BANGLA to "পিন লক বন্ধ আছে।"),
        "enter_new_pin" to mapOf(AppLanguage.ENGLISH to "Enter 4-digit PIN", AppLanguage.BANGLA to "৪ সংখ্যার পিন লিখুন"),
        "submit" to mapOf(AppLanguage.ENGLISH to "Submit", AppLanguage.BANGLA to "জমা দিন"),
        "delete_confirm" to mapOf(AppLanguage.ENGLISH to "Are you sure you want to delete?", AppLanguage.BANGLA to "আপনি কি নিশ্চিত মুছে ফেলতে চান?"),
        "backup_desc" to mapOf(AppLanguage.ENGLISH to "Copy backup string to safely store your offline transactions.", AppLanguage.BANGLA to "আপনার সমস্ত তথ্য সুরক্ষিত রাখতে ব্যাকআপ কপি করুন।"),
        "restore_desc" to mapOf(AppLanguage.ENGLISH to "Paste backup string to restore your previous transactions.", AppLanguage.BANGLA to "পূর্বে কপি করা ব্যাকআপ পেস্ট করে রিস্টোর করুন।"),
        "paste_here" to mapOf(AppLanguage.ENGLISH to "Paste backup here...", AppLanguage.BANGLA to "ব্যাকআপ কোড পেস্ট করুন..."),
        "restore_btn" to mapOf(AppLanguage.ENGLISH to "Restore Now", AppLanguage.BANGLA to "রিস্টোর করুন"),
        "current_month_spending" to mapOf(AppLanguage.ENGLISH to "Current Month Spending", AppLanguage.BANGLA to "চলতি মাসের ব্যয়"),
        "budget_limit_lbl" to mapOf(AppLanguage.ENGLISH to "Budget Limit: ", AppLanguage.BANGLA to "বাজেট সীমা: "),
        "not_set" to mapOf(AppLanguage.ENGLISH to "Not Set", AppLanguage.BANGLA to "সেট করা নেই"),
        "biometrics" to mapOf(AppLanguage.ENGLISH to "Biometric Authentication", AppLanguage.BANGLA to "বায়োমেট্রিক অথেন্টিকেশন"),
        "biometrics_desc" to mapOf(
            AppLanguage.ENGLISH to "Use Fingerprint or Face Lock if available",
            AppLanguage.BANGLA to "ফিঙ্গারপ্রিন্ট অথবা ফেস লক ব্যবহার করুন"
        ),
        "biometric_prompt_title" to mapOf(
            AppLanguage.ENGLISH to "Biometric Security",
            AppLanguage.BANGLA to "বায়োমেট্রিক নিরাপত্তা"
        ),
        "biometric_prompt_subtitle" to mapOf(
            AppLanguage.ENGLISH to "Scan fingerprint or face to unlock",
            AppLanguage.BANGLA to "আনলক করতে ফিঙ্গারপ্রিন্ট বা ফেস স্ক্যান করুন"
        ),
        "biometrics_not_ready" to mapOf(
            AppLanguage.ENGLISH to "Biometrics not available or not enrolled",
            AppLanguage.BANGLA to "বায়োমেট্রিক উপলব্ধ নয় বা সেটআপ করা নেই"
        ),
        "use_pin" to mapOf(AppLanguage.ENGLISH to "Use PIN", AppLanguage.BANGLA to "পিন ব্যবহার করুন")
    )


    fun get(key: String, lang: AppLanguage): String {
        return texts[key]?.get(lang) ?: key
    }
}

val LocalAppLanguage = compositionLocalOf { AppLanguage.ENGLISH }
