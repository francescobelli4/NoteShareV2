package app.utils;


import java.io.IOException;
import java.nio.file.Path;
import java.util.logging.Logger;

public class TokenManager {

    private static final Logger LOGGER = Logger.getLogger("TokenManager");
    private static final String TOKEN_FILE_NAME = "access_token.txt";

    private static final Path accessTokenPath = Utils.getAppDir().resolve(TOKEN_FILE_NAME);

    private TokenManager() { }

    /**
     * This function should save the access token in a file
     * @param token the received access token
     */
    public static void saveToken(String token) {

        try {
            Utils.createFile(accessTokenPath, token);
        } catch (IOException _) {
            LOGGER.severe("Failed writing access token to file");
        }
    }

    /**
     * This function should erase the saved token
     */
    public static void deleteToken() {

        try {
            Utils.deleteFile(accessTokenPath);
        } catch (IOException _) {
            LOGGER.severe("Failed writing access token to file");
        }
    }

    public static String getToken() throws IOException {
        if (Utils.findFile(accessTokenPath).isEmpty()) return null;
        return Utils.readFile(accessTokenPath);
    }
}
