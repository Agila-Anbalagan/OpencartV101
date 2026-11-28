package utilities;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import testBase.BaseClass;

public class ExtentReportManager implements ITestListener
{
	
	public ExtentSparkReporter sparkReporter;       // UI of the Report
	public ExtentReports extent;                  // populate common info on the report
	public ExtentTest test;                // creating test case entries in the report and update status of the test methods
	
	String repName;
	
	public void onStart(ITestContext testContext)
	{
		/*SimpleDateFormat df=new SimpleDateFormat("yyyy.MM.dd.HH.mm.ss");
		Date dt=new Date();
		String currentdatetimestamp = df.format(dt);
		*/
		
		String timestamp = new SimpleDateFormat("yyyy.MM.dd.HH.mm.ss").format(new Date());     // time stamp
		
		repName = "Test-Report-" + timestamp + ".html";
		
		sparkReporter = new ExtentSparkReporter(".\\reports\\" + repName);   			// specify the location of the report
		
		sparkReporter.config().setDocumentTitle("Atomation Report");     			//Title of Report
		sparkReporter.config().setReportName("Functional Testing");       				//name of the Report
		sparkReporter.config().setTheme(Theme.STANDARD);   
		
		extent=new ExtentReports();
		extent.attachReporter(sparkReporter);
		
		extent.setSystemInfo("Application", "opencart");
		extent.setSystemInfo("Module", "Admin");
		extent.setSystemInfo("Sub Module", "Customers");
		
		extent.setSystemInfo("User Name", System.getProperty("user.name"));
		
		extent.setSystemInfo("Environment", "QA");
		
		String os = testContext.getCurrentXmlTest().getParameter("os");
		extent.setSystemInfo("Operating System", os);
		
		String browser = testContext.getCurrentXmlTest().getParameter("browser");
		extent.setSystemInfo("Browser", browser);
		
		List <String>  includedGroups = testContext.getCurrentXmlTest().getIncludedGroups();
		if(!includedGroups.isEmpty())
		{
			extent.setSystemInfo("Groups", includedGroups.toString());
		}
		
		
	}
	
	public void onTestSuccess(ITestResult result)
	{
		test = extent.createTest(result.getTestClass().getName());          		//in report - display the class name - create a new entry in the report
		test.assignCategory(result.getMethod().getGroups());						// to display groups in reports
		test.log(Status.PASS, result.getName()+ "got successfully exceuted");    			
	}
	
	public void onTestFailure(ITestResult result)
	{
		test = extent.createTest(result.getTestClass().getName());        				//in report - display the class name - create a new entry in the report
		test.assignCategory(result.getMethod().getGroups());							// to display groups in reports
		
		test.log(Status.FAIL, result.getName() + "got failed");    							
		test.log(Status.INFO, result.getThrowable().getMessage());
		
		//attach screenshot of the failure
		
		try
		{
			String imgPath = new BaseClass().captureScreen(result.getName());
			test.addScreenCaptureFromPath(imgPath);
		}
		catch(IOException e1)
		{
			e1.printStackTrace();
		}
		
	}
	
	public void onTestSkipped(ITestResult result)
	{
		test = extent.createTest(result.getTestClass().getName());  
		test.assignCategory(result.getMethod().getGroups());
		
		test.log(Status.SKIP,result.getName() + "got skipped");  
		test.log(Status.INFO, result.getThrowable().getMessage());
	}
	
	public void onFinish(ITestContext context)
	{
		extent.flush();
		
		// i want to open the report automatically - for this purpose only below code. 
		
		String pathOfExtentReport = System.getProperty("user.dir")+"\\reports\\"+repName;
		File extentReport = new File (pathOfExtentReport);
		
		try {
			Desktop.getDesktop().browse(extentReport.toURI());
		}
		catch(IOException e)
		{
			e.printStackTrace();
		}
		
		
		//automatically send the email - report send to team
		
		/*
		try {
		    URL url = new URL("file:///" + System.getProperty("user.dir") + "\\reports\\" + repName);

		    // Create the email message
		    ImageHtmlEmail email = new ImageHtmlEmail();
		    email.setDataSourceResolver(new DataSourceUrlResolver(url));
		    email.setHostName("smtp.googlemail.com");
		    email.setSmtpPort(465);
		    email.setAuthenticator(new DefaultAuthenticator("agilaa9696@gmail.com", "Agila@123"));
		    email.setSSLOnConnect(true);
		    email.setFrom("agilaa9696@gmail.com"); 		// Sender
		    email.setSubject("Test Results");
		    email.setMsg("Please find Attached Report....");
		    email.addTo("agila84625@gmail.com"); 		// Receiver
		    email.attach(url, "extent report", "please check report...");
		    email.send(); // send the email
		}
		catch(Exception e) {
		    e.printStackTrace();
		}
		
		*/
		
		
	}
}
