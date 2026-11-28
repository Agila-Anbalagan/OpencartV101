package testCases;

import org.testng.Assert;
import org.testng.annotations.Test;

import pageObjects.HomePage;
import pageObjects.LoginPage;
import pageObjects.MyAccountPage;
import testBase.BaseClass;
import utilities.DataProviders;

public class TC003_LoginDDT extends BaseClass {

	@Test(dataProvider = "LoginData", dataProviderClass = DataProviders.class, groups="Datadriven")  // getting data provider from different class
	public void verify_loginDDT(String email, String pwd, String expres) {
		logger.info("****** Starting TC003_LoginDDT *******");
		try
		{
		// HomePage
		HomePage hp = new HomePage(driver);
		hp.clickMyAccount();
		hp.clickLogin();

		// LoginPage
		LoginPage lp = new LoginPage(driver);
		lp.setEmail(email);
		lp.setPassword(pwd);
		lp.clickLogin();

		// MyAccount
		MyAccountPage myAcc = new MyAccountPage(driver);
		boolean targetPage = myAcc.isMyAccountPageExists();
		
		/*
		 Data is valid - login success - test pass - logout
						 login failed - test fail
		 Data is invalid - login success - test fail - logout
		 				   login failed - test pass
		 */
		if(expres.equalsIgnoreCase("Valid"))
		{
			if(targetPage==true)
			{
				myAcc.clickLogout();
				Assert.assertTrue(true);
			}
			else
			{
				Assert.assertTrue(false);
			}
		}
		if(expres.equalsIgnoreCase("Invalid"))
		{
			if(targetPage==true)
			{
				myAcc.clickLogout();
				Assert.assertTrue(false);
			}
			else
			{
				Assert.assertTrue(true);
			}}
		}catch(Exception e)
		{
			Assert.fail();}

		logger.info("***** Finished TC003_LoginDDT ******");
	}}