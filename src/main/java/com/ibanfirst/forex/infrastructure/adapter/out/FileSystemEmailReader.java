package com.ibanfirst.forex.infrastructure.adapter.out;

import com.ibanfirst.forex.application.port.out.EmailReader;
import com.ibanfirst.forex.domain.exception.ErrorCodes;
import com.ibanfirst.forex.domain.exception.ReadFileException;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Slf4j
public class FileSystemEmailReader implements EmailReader {

	private static final String TXT = ".txt";

	@Override
	public String readEmailContent(String filePath) {
		validateFilePath(filePath);

		Path path = Paths.get(filePath);
		validateFileExists(path, filePath);
		validateFileType(path, filePath);

		return readFileContent(path, filePath);
	}

	private void validateFilePath(String filePath) {
		if (filePath == null) {
			log.error("File path is null");
			throw new ReadFileException(ErrorCodes.INVALID_INPUT, "File path cannot be null");
		}

		if (filePath.trim().isEmpty()) {
			log.error("File path is empty");
			throw new ReadFileException(ErrorCodes.INVALID_INPUT, "File path cannot be empty");
		}
	}

	private void validateFileExists(Path path, String filePath) {
		if (!Files.exists(path)) {
			log.error("File does not exist: {}", filePath);
			throw new ReadFileException(ErrorCodes.FILE_NOT_FOUND, "File does not exist: " + filePath);
		}
	}

	private void validateFileType(Path path, String filePath) {
		if (!Files.isRegularFile(path)) {
			log.error("Path is not a regular file: {}", filePath);
			throw new ReadFileException(ErrorCodes.FILE_READ_ERROR, "Path is not a regular file: " + filePath);
		}

		String fileName = path.getFileName().toString().toLowerCase();
		if (!fileName.endsWith(TXT)) {
			log.error("File must be a .txt file: {}", filePath);
			throw new ReadFileException(ErrorCodes.FILE_READ_ERROR, "File must be a .txt file, but got: " + fileName);
		}
	}

	private String readFileContent(Path path, String filePath) {
		try {
			log.info("Reading file: {}", filePath);
			String content = Files.readString(path);

			if (content.trim().isEmpty()) {
				log.warn("File is empty: {}", filePath);
				throw new ReadFileException(ErrorCodes.FILE_READ_ERROR, "File is empty: " + filePath);
			}

			log.debug("Successfully read file: {}", filePath);
			return content;
		} catch (IOException e) {
			log.error("Failed to read file: {}", filePath, e);
			throw new ReadFileException(ErrorCodes.FILE_READ_ERROR, "Failed to read file: " + filePath + ". Reason: " + e.getMessage(), e);
		} catch (OutOfMemoryError e) {
			log.error("File too large to read: {}", filePath, e);
			throw new ReadFileException(ErrorCodes.FILE_READ_ERROR, "File is too large to read: " + filePath, e);
		}
	}
}
