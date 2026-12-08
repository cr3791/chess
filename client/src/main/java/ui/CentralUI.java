package ui;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

import client.websocket.NotificationHandler;
import client.websocket.WebSocketFacade;
import websocket.messages.ServerMessage;

public class CentralUI {
    private ServerFacade facade;
    private PostLoginUI postUI;
    private PreLoginUI preUI;
    private GamePlayUI gpUI;
    //private final WebSocketFacade ws;
    private State state;

    public CentralUI() {
        facade = new ServerFacade(8080);
        /*
        try {
            ws = new WebSocketFacade("https://localhost:8080");
        } catch (Exception ex){
            throw new RuntimeException(ex.getMessage());
        }
         */
        postUI = new PostLoginUI(facade); //add ws back
        preUI = new PreLoginUI(facade);
        gpUI = new GamePlayUI(facade); // add ws back
        state = new State();
        //ws.addMessageHandler(gpUI);
    }

    public void run(){
        Scanner scanner = new Scanner(System.in);
        System.out.print("Welcome to 240 Chess, future Grandmaster. Type Help to get started\n\n");

        while(true){
            System.out.printf("{%s} >>> ",state.getState());
            String line = scanner.nextLine();

            try{
                eval(line);
                if(state.isQuit()){
                    break;
                }
            } catch (RuntimeException ex){
                System.out.print("You Failure\n\n");
            }
        }
    }

    private void eval(String line){
        List<String> input = new ArrayList<>();
        input.addAll(Arrays.asList(line.toLowerCase().split(" ")));
        if (input.isEmpty()){
            input.addFirst("help");
        }
        switch (state.getState()){
            case "Logged In":
                state = postUI.eval(input, state);
                break;
            case "Logged Out":
                state = preUI.eval(input, state);
                break;
            case "In Game":
                state = gpUI.eval(input, state);
                break;
        }
        System.out.print(state.getMessage());
        if(state.getState().equals("In Game")){
            System.out.print(state.drawGame());
            state.makeBoard();
        }
    }
}
