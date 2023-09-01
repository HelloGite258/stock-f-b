//package com.hash;
//
//import lombok.extern.slf4j.Slf4j;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.test.context.junit4.SpringRunner;
//import oshi.SystemInfo;
//import oshi.hardware.GlobalMemory;
//
//import java.text.DecimalFormat;
//
//@RunWith(SpringRunner.class)
//@SpringBootTest
//@Slf4j
//public class StudyApplicationTests {
//
//
//	@Test
//	public void contextLoads() throws InterruptedException {
//		while(true) {
//			SystemInfo systemInfo = new SystemInfo();
//			GlobalMemory memory = systemInfo.getHardware().getMemory();
//			long totalByte = memory.getTotal();
//			long acaliableByte = memory.getAvailable();
//
//			log.info("内存大小 = {},内存使用率 ={}",formatByte(totalByte),new DecimalFormat("#.##%").format((totalByte-acaliableByte)*1.0/totalByte));
//			Thread.sleep(500);
//		}
//	}
//
//	public static String formatByte(long byteNumber){
//		double FORMAT = 1024.0;
//		double kbNumber = byteNumber/FORMAT;
//		if(kbNumber<FORMAT){
//			return new DecimalFormat("#.##KB").format(kbNumber);
//		}
//		double mbNumber = kbNumber/FORMAT;
//		if(mbNumber<FORMAT){
//			return new DecimalFormat("#.##MB").format(mbNumber);
//		}
//		double gbNumber = mbNumber/FORMAT;
//		if(gbNumber<FORMAT){
//			return new DecimalFormat("#.##GB").format(gbNumber);
//		}
//		double tbNumber = gbNumber/FORMAT;
//		return new DecimalFormat("#.##TB").format(tbNumber);
//	}
//}
