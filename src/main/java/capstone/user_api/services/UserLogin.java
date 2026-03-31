package capstone.user_api.services;

public class UserLogin {
    private String login;
    private String password;

    public UserLogin(String login, String password) {
        this.login = login;
        this.password = password;
    }

    public UserLogin() {
    }

    public String getLogin() {
        if(login==null || password==null) {
         throw  new NullPointerException("Login or password is null");
        }
        else if(login.isEmpty() || password.isEmpty()) {
            throw  new IllegalArgumentException("Login or password is empty");
        }

        return login;
    }

}
