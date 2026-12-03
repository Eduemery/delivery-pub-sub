package delivery.subscriber;

import delivery.model.PedidoEvento;
import delivery.model.eNum.TipoEvento;
import delivery.service.IPedidoService;

import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Flow.Subscriber;
import java.util.concurrent.Flow.Subscription;

public class ClienteSubscriber implements Subscriber<PedidoEvento> {

    private CountDownLatch latch;
    private IPedidoService pedidoService;

    public ClienteSubscriber(CountDownLatch latch, IPedidoService pedidoService){
        this.latch = latch;
        this.pedidoService = pedidoService;
    }

    @Override
    public void onSubscribe(Subscription subscription) {
        subscription.request(1000);
    }

    @Override
    public void onNext(PedidoEvento evento) {
        if(evento.getEvento() == TipoEvento.PEDIDO_ACEITO_RESTAURANTE){
            Random random = new Random();
            int a = random.nextInt(5);
            System.out.println("\nCliente recebeu: " + evento.getMensagemEvento() + " - " + evento.getHoraEvento());
            if(a == 0){
                System.out.println("\nCliente cancelou o pedido: " + evento.getNumeroPedido() + " - " + evento.getHoraEvento());
                pedidoService.cancelarPedido(evento.getNumeroPedido());
            }
        }

        if(evento.getEvento() == TipoEvento.ENTREGA_EM_ANDAMENTO){
            System.out.println("\nCliente recebeu: " + evento.getMensagemEvento() + " - " + evento.getHoraEvento());
        }
        if(evento.getEvento() == TipoEvento.CANCELAMENTO_PEDIDO){
            System.out.println("\nCliente recebeu: " + evento.getMensagemEvento() + " - " + evento.getHoraEvento());
        }
    }

    @Override
    public void onError(Throwable throwable) {
        throwable.printStackTrace();
        this.latch.countDown();
    }

    @Override
    public void onComplete() {
        System.out.println("\nComunicação encerrada com o cliente");
        this.latch.countDown();
    }
}
