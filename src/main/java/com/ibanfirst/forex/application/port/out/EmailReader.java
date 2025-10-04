package com.ibanfirst.forex.application.port.out;


/**
 * Secondary port for reading email content from files
 * This is the output boundary for infrastructure concerns
 */
public interface EmailReader {
	/**
	 * Read email content from a file
	 *
	 * @param filePath path to the file
	 * @return email content as string
	 * @throws com.ibanfirst.forex.domain.exception.ReadFileException if reading fails
	 */
	String readEmailContent(String filePath);
}
