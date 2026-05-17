package jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Savepoint;
import java.util.Scanner;

public class RealTimeUPIBankingSystem {

	private static final String URL ="jdbc:mysql://localhost:3306/bank_database";

	private static final String USERNAME = "root";

	private static final String PASSWORD = "Raji6@mysql";

	public static void main(String[] args) {

		Connection con = null;

		Scanner sc = new Scanner(System.in);

		try {

			// LOAD DRIVER
			Class.forName("com.mysql.cj.jdbc.Driver");

			// ESTABLISH CONNECTION
			con = DriverManager.getConnection(URL, USERNAME, PASSWORD);

			// START TCL
			con.setAutoCommit(false);

			System.out.println("<---- Welcome To Bank SISA ---->");

			// 
			// SENDER VALIDATION
			//

			int senderUPI = 0;
			String senderName = "";
			int senderBalance = 0;

			while (true) { //executes until correct upi_id entered

				System.out.println("Enter the Sender's upi_id:");

				senderUPI = sc.nextInt();

				PreparedStatement senderStmt =con.prepareStatement(
								"SELECT * FROM customers WHERE upi_id=?");

				senderStmt.setInt(1, senderUPI);

				ResultSet senderRes = senderStmt.executeQuery();

				if (senderRes.next()) {

					senderName = senderRes.getString("name");

					senderBalance = senderRes.getInt("balance");

					System.out.println("Selected Sender is : " + senderName);

					break;
				}

				else {

					System.out.println("Invalid upi_id check once and  ReEnter:");
				}
			}

			//
			// RECEIVER VALIDATION
			// 

			int receiverUPI = 0;
			String receiverName = "";

			while (true) {

				System.out.println("Enter the Receiver's upi_id:");

				receiverUPI = sc.nextInt();

				// SAME UPI CHECK

				if (senderUPI == receiverUPI) {

					System.out.println("Sender and Receiver upi_id cannot be same");

					continue;
				}

				PreparedStatement receiverStmt =con.prepareStatement(
								"SELECT * FROM customers WHERE upi_id=?");

				receiverStmt.setInt(1, receiverUPI);

				ResultSet receiverRes =receiverStmt.executeQuery();

				if (receiverRes.next()) {

					receiverName =receiverRes.getString("name");

					System.out.println("Selected Receiver is : "+ receiverName);

					break;
				}

				else {

					System.out.println(
							"Invalid upi_id check once and reenter");
				}
			}

			//
			// ENTER AMOUNT
			// 

			System.out.println(
					"Enter the amount to send for "
							+ receiverName + " :");

			int amount = sc.nextInt();

			// INVALID AMOUNT CHECK

			if (amount <= 0) {

				System.out.println("Invalid amount entered");
				//

				con.rollback();

				return;
			}

			System.out.println("Processing........");
            Thread.sleep(5000);
			// 
			// INSUFFICIENT BALANCE
			// 

			if (senderBalance < amount) {

			    System.out.println("Insufficient balance check once");
			    // Showing available balance

			    System.out.println(
			            "Available balance is : "
			                    + senderBalance);

			    con.rollback();

			    return;
			}

			// SETTING SAVEPOINT

			Savepoint sp = con.setSavepoint();

			//
			// DEBIT SENDER
			//

			PreparedStatement debitStmt =con.prepareStatement(
					"UPDATE customers " +"SET balance = balance - ? WHERE upi_id=?");

			debitStmt.setInt(1, amount);

			debitStmt.setInt(2, senderUPI);

			int debitResult = debitStmt.executeUpdate();

			//
			// CREDIT RECEIVER
			//

			PreparedStatement creditStmt =con.prepareStatement("UPDATE customers " +
									"SET balance = balance + ? WHERE upi_id=?");

			creditStmt.setInt(1, amount);

			creditStmt.setInt(2, receiverUPI);

			int creditResult =creditStmt.executeUpdate();
			// 
			// TRANSACTION VALIDATION checking 
			// 

			if (debitResult == 1 && creditResult == 1) {

				con.commit();

				System.out.println("Amount " + amount + " sent to " +receiverName +
						" Successfully");

				// UPDATED BALANCE

				PreparedStatement balanceStmt =
						con.prepareStatement(
								"SELECT balance FROM customers WHERE upi_id=?");

				balanceStmt.setInt(1, senderUPI);

				ResultSet balanceRes =
						balanceStmt.executeQuery();

				if (balanceRes.next()) {
					System.out.println("Remaining balance : "+ balanceRes.getInt("balance"));
				}

			}

			else {

				con.rollback(sp);

				System.out.println("Payment failed");

				System.out.println("Type Yes to send else type No");

				String choice = sc.next();

				if (choice.equalsIgnoreCase("Yes")) {

					System.out.println("Restart the transaction again...");
				}

				else {

					System.out.println("Transaction Cancelled");
				}
			}

		}

		//This block executes whenever any error occurs inside the try block.
		catch (Exception e) {

			try {

				if (con != null) 
				{
					con.rollback();// otherwise senders money will lost

					System.out.println("Transaction failed Restart Transcation");
				}

			}

			catch (Exception e2) {

				e2.printStackTrace();
			}

			e.printStackTrace();
		}

		finally {

			try {

				if (con != null) {
					
					//Closes database connection.

					con.close();
				}

			}

			catch (Exception e) {

				e.printStackTrace();
			}
		}
	}
}