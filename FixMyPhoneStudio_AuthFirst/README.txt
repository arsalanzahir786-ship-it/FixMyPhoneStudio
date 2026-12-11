FixMyPhone Studio — Java 17 / Eclipse
Import: File > Import > General > Existing Projects into Workspace > Select archive file.
Run src/app/FixMyPhoneMain.java as Java Application.
27 top-level classes, 2 interfaces, 2 enums, 10 packages. No external libraries.
Data: ~/.fixmyphone/shop.dat. Back up this file before upgrading. Older estimates lack reservation metadata; restore their cancelled stock manually. Prices are manually entered; payments are local records only.
Start with app, then devices/staff, repair, finance/inventory/customers, and ui. Theme controls colors and buttons; Dashboard controls repair workflow and navigation. Separate panels handle other pages.

LOGIN UPDATE
Admin username: admin
Admin password: Admin@123
Create employee accounts from Employees in the admin sidebar. Employee passwords
are hashed locally. This is a classroom demonstration, not production security.
Admin can delete any order. Paid order deletion does not issue a refund; the payment stays
in the permanent payment ledger and in the revenue record (see LEDGER UPDATE below). Completed repair parts remain consumed; pending reserved parts
are restored. Technician completed-job counts remain historical.

RECHECKED EDITION
Import as a separate project named FixMyPhoneStudio_Rechecked. Configure a JDK 17 or newer and select JavaSE-17 in Eclipse. Do not paste individual files into the older project.

PROJECT REQUIREMENTS UPDATE (added features)
- Interface variables: Chargeable.MIN_LABOUR and Diagnosable.DEFAULT_FAULT (used in Technician).
- finally blocks: DataStore.save (removes temp file) and TextFiles.exportRepairs (closes the file).
- Separate catch blocks: Dashboard.runSafely catches NumberFormatException, then
  IllegalArgumentException / IllegalStateException, then Exception.
- Menu bar (File, Go to, Help) built in Dashboard.buildMenu().
- Check box: "Urgent repair" in New repair; "Show receipt after payment" in Payment.
- Radio buttons: payment method (Cash, Card, Bank transfer) in the Payment window.
- Enums: repair.RepairStatus and finance.PaymentMethod.
- Generics: storage.ImportResult<T> (own generic class); also Map<String,JButton> in Dashboard.
- Boxing / auto-boxing: comments in RepairJob (quotedParts, getTax) and Technician (customLabour).
- File handling: storage.TextFiles uses FileWriter + BufferedWriter (File > Export repairs to CSV file)
  and FileReader + BufferedReader (File > Import customers from text file; one "name,contact" per line).
- JTextArea is also used in the About and Import windows.
- Hybrid inheritance is explained in a comment above the Technician class.
- Existing saved data (shop.dat) still loads: only one new field (urgent) was added to RepairJob.

SIMPLE CODE UPDATE
- All screens were rewritten in a simple, beginner-friendly style: one statement per line,
  no lambdas, no streams, no method references, no long one-line methods.
- Event handling uses the classic delegation model: each screen implements ActionListener,
  buttons and menu items are the event sources, and actionPerformed() decides what to do.
- The search box now works with the Search button (or the Enter key) and the status filter.
- Features, packages and the saved data file are the same as before; old shop.dat files still load.

NOTIFICATION + CUSTOMER DELETE + MODERN UI UPDATE
- notifications.Notifier: when a repair is completed, a "phone is ready to collect" message is
  shown and saved in ~/.fixmyphone/notifications.txt (simulated SMS, no external service).
- Customers page: new "Delete customer" button. A customer who still has repair orders cannot be
  deleted (delete those orders first), because the list is rebuilt from the orders.
- ui.ModernDialog replaces JOptionPane everywhere (coloured title bar, white card, flat buttons).
- ui.ReceiptView: the receipt is now a card (details, amounts, total, PAID / UNPAID badge).
  "Save text" and "Print" still use the plain-text receipt.

CUSTOMER WEBSITE (local demonstration)
Run app.FixMyPhoneMain in Eclipse with Java 17, then open http://localhost:8080.
Register a customer account, sign in, submit phone details and optional JPEG, and book.
Bookings share the desktop shop object; reopen Repair Jobs to refresh the table.
The first available technician is provisionally assigned. Uploaded photos are stored in
~/.fixmyphone/portal/job-ID.jpg; they are not displayed in the existing desktop UI.
For AI, set GEMINI_API_KEY in Eclipse Run Configurations > Environment before launch.
Optional GEMINI_MODEL overrides gemini-2.5-flash. Without a key the assessment is explicitly offline.
Use only a provider/account you are eligible to use; verify free quota and do not enable billing.
The app sends phone details/photo to the AI provider only when consultation is requested.
This is a localhost classroom prototype, not a production internet deployment. Existing desktop
credentials are unchanged. Customer accounts use salted PBKDF2; sessions reset on restart.
No live AI call was tested without credentials. Catalogue prices are parts-only, not final quotations.

UPDATED STARTUP
Import this ZIP via File > Import > General > Existing Projects into Workspace > Select archive file. Use Java 17 or newer, no module-info.java. Run app.FixMyPhoneMain, then click Open customer website. If port 8080 is occupied the app chooses another local port and displays it. Keep the desktop application running. For AI, set GEMINI_API_KEY in Eclipse Run Configurations > Environment (do not share the key). Without it the assessment is offline. The standalone web.CustomerPortal main is for testing only; do not run simultaneously with the desktop app. Local demo only, not a production deployment.

WEBSITE LINK + NOTIFICATIONS + REVENUE UPDATE
- Customer photos: photos uploaded on the website are shown in the desktop app. Repair Jobs has a
  "Photo" column and a "Customer photo" button (select an order, click the button). Class: storage.PhotoStore.
- Website accounts are linked to Customer records: when a customer registers on the website, the shop looks for
  a customer with the same contact number and links the email to it (a new Customer is created if there is none).
  The Customers page has a "Website account" column. One contact number can belong to only one website account.
  Orders created at the shop desk for a linked customer (same contact number) also appear in "My Repairs" on the website.
  Old orders with the same contact number are attached to the account when it is created.
- Notifications are now sent at three stages: 1) phone received (desktop intake and website booking),
  2) estimate ready (after the quotation is approved), 3) repaired and ready to collect (as before).
  Messages are saved in ~/.fixmyphone/notifications.txt. The website shows them under "Messages from the shop"
  (GET /notifications, only the messages of the signed-in customer).
- Revenue record: Reports page (admin) now has a Revenue record with Today / This month / This year cards and
  Daily / Monthly / Yearly tables (paid jobs and money received per period) and "Export revenue to CSV".
  Class: finance.RevenueReport (enum Period). Revenue is counted on the day the payment was recorded
  (RepairJob.paidDate). Jobs paid in older versions have no payment date, so their intake date is used.
  (The revenue now reads the permanent ledger described below.)
- Old shop.dat files still load (only new fields were added: Customer.email, RepairJob.portalEmail, RepairJob.paidDate).
  Deleting an order also deletes its website photo (the payment stays in the ledger, see below).

LEDGER UPDATE (permanent payments, dates, cash / card / online)
- Permanent payment ledger: every payment is written to RepairShop's ledger (finance.LedgerEntry: entry number, date,
  order number, customer, contact, device, method, amount). Entries keep their own copy of the details and are never
  removed, so deleting an order does NOT change the revenue record. The Overview/Reports REVENUE card, the COLLECTED
  card on Repair Jobs and the Daily/Monthly/Yearly tables all read the ledger.
  An older shop.dat gets its ledger built once from the orders that are already paid (payments of orders that were
  deleted in older versions are lost, they were never saved).
- Payment methods: Cash, Card and Online (the old "Bank transfer" is now "Online (bank transfer)"; old saved jobs still work).
  Reports (admin) has three tabs: "Status and revenue", "Payment methods" (totals for cash / card / online and a
  Daily/Monthly/Yearly split) and "Payment ledger" (all payments, filter by method, shows if the order is Active or
  Deleted, "Export ledger to CSV"). Old payments without a saved method are shown as "Not recorded".
- Registration date and completion date: every order has a registration date (the day it was created at the desk or
  booked on the website). When the technician presses Complete, a window asks for the completion date (default today,
  format yyyy-MM-dd; it cannot be before the registration date or in the future). The new "Completion date" button
  adds or corrects the date of a finished job (also for jobs finished in older versions). Both dates are shown in the
  Repair Jobs table, the receipt, the CSV export, the ready-to-collect message and the website "My Repairs" list.

LOW STOCK WARNING + FAULT / TECHNICIAN UPDATE
- Low stock warning: a part with 2 or fewer pieces left (SparePart.LOW_STOCK_LIMIT) is "about to run out".
  * A warning window lists these parts right after signing in (admin and employees).
  * A yellow warning banner is shown on the Repair Jobs page and on Parts & Pricing.
  * Parts & Pricing colours rows yellow (low stock) or red (out of stock); Availability shows
    "Low stock - reorder" or "Out of stock".
  * When an estimate takes a part from stock and only 2 or fewer are left, a warning window appears.
  New class: ui.StockWarning. New methods: SparePart.isLowStock(), isOutOfStock(), describe();
  RepairShop.getLowStockParts().
- Repair Jobs: new "Fault" column, and a details line under the table. Select a job to see its fault and
  "Repaired by: <technician> (<specialty>) on <completion date>" (or "Assigned to ..." if not finished yet).
  Search also matches the fault and the technician name. Dashboard implements ListSelectionListener for this.
- No new saved fields: old shop.dat files still load.
