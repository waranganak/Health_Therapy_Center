package lk.ijse.therapy.bo.custom.impl;

import lk.ijse.therapy.bo.custom.UserBO;
import lk.ijse.therapy.config.FactoryConfiguration;
import lk.ijse.therapy.dao.DAOFactory;
import lk.ijse.therapy.dao.DAOType;
import lk.ijse.therapy.dao.custom.UserDAO;
import lk.ijse.therapy.dto.UserDTO;
import lk.ijse.therapy.entity.User;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserBOImpl implements UserBO {

    UserDAO userDAO = DAOFactory.getInstance().getDAO(DAOType.USER);

    private Session getSession() {
        return FactoryConfiguration.getInstance().getSession();
    }

    @Override
    public boolean saveUser(UserDTO userDTO) {
        Transaction transaction = getSession().beginTransaction();
        try {
            User user = new User();
            user.setUserID(userDTO.getUserID());
            user.setUserFullName(userDTO.getUserFullName());
            user.setUserEmail(userDTO.getUserEmail());
            user.setUserRole(userDTO.getUserRole());
            user.setUserName(userDTO.getUserName());
            user.setUserPassword(userDTO.getUserPassword());

            boolean isSaved = userDAO.save(user);
            if (isSaved) {
                transaction.commit();
                return true;
            } else {
                transaction.rollback();
                return false;
            }
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
            throw new RuntimeException("Error saving user");
        }
    }

    @Override
    public boolean updateUser(String UserName, String UserEmail, String UserNewPassword) {
        Transaction transaction = getSession().beginTransaction();
        try {
            boolean isUpdated = userDAO.updateUser(UserName, UserEmail, UserNewPassword);
            if (isUpdated) {
                transaction.commit();
                return true;
            } else {
                transaction.rollback();
                return false;
            }
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
            throw new RuntimeException("Error updating user");
        }
    }

    @Override
    public boolean findUser(String username) {
        Transaction transaction = getSession().beginTransaction();
        try {
            boolean exists = userDAO.findUser(username);
            transaction.commit();
            return exists;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
            throw new RuntimeException("Error finding user");
        }
    }

    @Override
    public String findPassWord(String username, String role) {
        Transaction transaction = getSession().beginTransaction();
        try {
            User user = userDAO.findPassWord(username, role);
            transaction.commit();
            return (user != null) ? user.getUserPassword() : null;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
            throw new RuntimeException("Error finding password");
        }
    }

    @Override
    public List<UserDTO> getUserDetails(String UserName) {
        Transaction transaction = getSession().beginTransaction();
        try {
            List<User> users = userDAO.getALLByUserName(UserName);
            List<UserDTO> userDTOList = new ArrayList<>();
            for (User user : users) {
                UserDTO userDTO = new UserDTO(
                        user.getUserID(),
                        user.getUserFullName(),
                        user.getUserEmail(),
                        user.getUserRole(),
                        user.getUserName(),
                        user.getUserPassword()
                );
                userDTOList.add(userDTO);
            }
            transaction.commit();
            return userDTOList;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean update(UserDTO userDTO) {
        Transaction transaction = getSession().beginTransaction();
        try {
            // 💡 ඩේටාබේස් එකෙන් ඔබ්ජෙක්ට් එක ගන්න එක DAO එකට භාර දුන්නා
            Optional<User> userOptional = userDAO.findByPK(userDTO.getUserID());
            if (userOptional.isPresent()) {
                User user = userOptional.get();
                user.setUserFullName(userDTO.getUserFullName());
                user.setUserEmail(userDTO.getUserEmail());

                boolean isUpdated = userDAO.update(user);
                if (isUpdated) {
                    transaction.commit();
                    return true;
                }
            }
            if (transaction != null) transaction.rollback();
            return false;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
            throw new RuntimeException("Error Updating user");
        }
    }

    @Override
    public boolean updatePassWord(UserDTO userDTO) {
        Transaction transaction = getSession().beginTransaction();
        try {
            Optional<User> userOptional = userDAO.findByPK(userDTO.getUserID());
            if (userOptional.isPresent()) {
                User user = userOptional.get();
                user.setUserName(userDTO.getUserName());
                user.setUserPassword(userDTO.getUserPassword());

                boolean isUpdated = userDAO.update(user);
                if (isUpdated) {
                    transaction.commit();
                    return true;
                }
            }
            if (transaction != null) transaction.rollback();
            return false;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
            throw new RuntimeException("Error Updating user password");
        }
    }

    @Override
    public String getNextID() {
        Transaction transaction = getSession().beginTransaction();
        try {
            Optional<String> lastPkOptional = userDAO.getLastPK();
            transaction.commit();
            if (lastPkOptional.isPresent()) {
                String lastPk = lastPkOptional.get();
                int nextId = Integer.parseInt(lastPk.replace("U", "")) + 1;
                return String.format("U%03d", nextId);
            } else {
                return "U001";
            }
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        }
    }
}